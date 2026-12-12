# WEBDEV2 — Week 9 Lab Answers

Name: Erika Jazly
Student ID: 2510184
GitHub repo: https://github.com/erikajazly07/webdev2
Date submitted: 2026-12-12

---

## Task 1 — One-to-One + One-to-Many Mappings

**Approach / explanation:**
For the bidirectional one-to-one mapping, \User\ was configured as the owning side holding \@JoinColumn(name = "profile_id")\ and \CascadeType.ALL\, while \UserProfile\ serves as the inverse side using \@OneToOne(mappedBy = "profile")\. For the bidirectional one-to-many mapping, \Employee\ owns the foreign key via \@ManyToOne(fetch = FetchType.LAZY)\ and \@JoinColumn(name = "department_id", nullable = false)\, while \Department\ declares \@OneToMany(mappedBy = "department", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)\. Bidirectional helper methods (\ddEmployee\, \emoveEmployee\, and \setProfile\) were added so both object references remain synchronized in memory.

**Code / endpoint(s) used (if applicable):**
\\\java
// User.java (Owning 1:1)
@OneToOne(cascade = CascadeType.ALL)
@JoinColumn(name = "profile_id")
private UserProfile profile;

// UserProfile.java (Inverse 1:1)
@OneToOne(mappedBy = "profile")
private User user;

// Department.java (Inverse 1:N with bidirectional helpers)
@OneToMany(mappedBy = "department", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
private List<Employee> employees = new ArrayList<>();

public void addEmployee(Employee e) {
    employees.add(e);
    e.setDepartment(this);
}

public void removeEmployee(Employee e) {
    employees.remove(e);
    e.setDepartment(null);
}

// Employee.java (Owning N:1)
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "department_id", nullable = false)
private Department department;
\\\

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
\\\	ext
=== TASK 1: 1:1 & 1:N BIDIRECTIONAL MAPPINGS ===
Hibernate: insert into user_profiles (avatar_url, bio) values (?, ?)
Hibernate: insert into app_users (created_at, email, profile_id, username) values (?, ?, ?, ?)
Hibernate: insert into departments (name) values (?)
Hibernate: insert into employees (department_id, full_name) values (?, ?)
Hibernate: insert into employees (department_id, full_name) values (?, ?)
Task 1 Saved Departments count: 1
\\\

**Reflection question:**
_Which entity owns the \Department\–\Employee\ relationship and why, and what value must \mappedBy\ contain?_

Your answer:
\Employee\ owns the relationship because, in relational database design, the "many" side (\employees\ table) holds the physical foreign key column (\department_id\). On the inverse \Department\ side, \mappedBy\ must contain \"department"\, which is the exact Java field name on the \Employee\ entity that owns the mapping.

---

## Task 2 — Many-to-Many Join Table + Association Entity

**Approach / explanation:**
Initially, a direct \@ManyToMany\ mapping uses \@JoinTable(name = "student_course", joinColumns = @JoinColumn(name = "student_id"), inverseJoinColumns = @JoinColumn(name = "course_id"))\ on \Student\ and \mappedBy = "courses"\ on \Course\. To store relationship metadata (\enrollmentDate\ and \grade\), the join table was promoted into an explicit \Enrollment\ association entity linked via two \@ManyToOne\ relationships. A composite \@UniqueConstraint\ (\uk_student_course\) on \(student_id, course_id)\ was added to prevent duplicate enrollments for the same student and course.

**Code / endpoint(s) used (if applicable):**
\\\java
@Entity
@Table(name = "enrollments", uniqueConstraints = {
    @UniqueConstraint(name = "uk_student_course", columnNames = {"student_id", "course_id"})
})
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate enrollmentDate;
    private String grade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
}
\\\

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
\\\	ext
=== TASK 2: N:M ASSOCIATION ENTITY & UNIQUE CONSTRAINT ===
Hibernate: insert into enrollments (course_id, enrollment_date, grade, student_id) values (?, ?, ?, ?)
Task 2 Initial Enrollment Saved.
Hibernate: insert into enrollments (course_id, enrollment_date, grade, student_id) values (?, ?, ?, ?)
Task 2 Duplicate Rejected as Expected: Duplicate entry '1-1' for key 'enrollments.uk_student_course'
\\\

**Reflection question:**
_When must a many-to-many relationship be modeled as an association entity instead of a direct \@ManyToMany\, and what did the unique constraint protect in your test?_

Your answer:
A many-to-many relationship must be modeled as an association entity whenever the link itself carries attributes (such as \enrollmentDate\ or \grade\) or requires independent querying/lifecycle management. In the test, the composite unique constraint \uk_student_course\ protected data integrity at the database level by rejecting a second enrollment row with the same \(student_id, course_id)\ pair.

---

## Task 3 — Fetch Strategies Experiment — LAZY vs EAGER

**Approach / explanation:**
With \Employee.department\ set to \FetchType.LAZY\, loading an \Employee\ inside a non-transactional method and calling \employee.getDepartment().getName()\ outside the persistence context reproduced a \LazyInitializationException\. Two fixes were implemented and compared using Hibernate SQL logs: wrapping the service method in \@Transactional\ so the session stays open for lazy initialization, and using a JPQL \JOIN FETCH\ query to load both entities in one round-trip.

**Code / endpoint(s) used (if applicable):**
\\\java
// Variant A: Fails outside transaction
public Employee getEmployeeOutsideTx(Long id) {
    return employeeRepository.findById(id).orElseThrow();
}

// Variant B: Fix 1 — @Transactional keeps session open (2 SQL queries)
@Transactional
public String getDepartmentNameTransactional(Long id) {
    Employee e = employeeRepository.findById(id).orElseThrow();
    return e.getDepartment().getName();
}

// Variant C: Fix 2 — JPQL JOIN FETCH (1 SQL query)
@Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE e.id = :id")
Optional<Employee> findByIdWithDepartment(@Param("id") Long id);
\\\

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
\\\	ext
=== TASK 3: LAZY VS TRANSACTIONAL VS JOIN FETCH ===
# Variant A (1 query executed, then throws exception):
org.hibernate.LazyInitializationException: could not initialize proxy [com.webdev2.tasktracker.model.Department#1] - no Session

# Variant B (@Transactional — 2 SELECT queries: 1 for Employee, 1 lazy SELECT for Department):
Task 3 Fix A (@Transactional): Software Engineering

# Variant C (JOIN FETCH — 1 single SELECT ... JOIN departments query):
Task 3 Fix B (JOIN FETCH): Software Engineering
\\\

**Reflection question:**
_What causes \LazyInitializationException\, and why is prefer-LAZY plus explicit fetch join/\@EntityGraph\ preferable to marking everything EAGER?_

Your answer:
\LazyInitializationException\ occurs when application code attempts to access an uninitialized lazy proxy or collection after the Hibernate \Session\ (persistence context) has already closed. Preferring \FetchType.LAZY\ with targeted \JOIN FETCH\ or \@EntityGraph\ queries is far better than marking associations \EAGER\ because \EAGER\ forces Hibernate to load deep object graphs on every query—even when unneeded—leading to N+1 query storms, Cartesian products, and excessive memory overhead.

---

## Task 4 — Cascade + orphanRemoval — Safe vs. Dangerous

**Approach / explanation:**
For \Department.employees\ (a true parent-child composition), \cascade = {CascadeType.PERSIST, CascadeType.MERGE}\ and \orphanRemoval = true\ were configured so removing an \Employee\ from \department.getEmployees()\ deletes that orphaned row from the database. Conversely, on shared-reference associations like \Course.enrollments\, \CascadeType.REMOVE\ and \CascadeType.ALL\ were deliberately avoided so deleting a \Student\ removes only their \Enrollment\ rows while the shared \Course\ survives intact.

**Code / endpoint(s) used (if applicable):**
\\\java
// Safe composition on Department.employees
@OneToMany(mappedBy = "department", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
private List<Employee> employees = new ArrayList<>();

// Safe shared reference on Course.enrollments (NO CascadeType.REMOVE)
@OneToMany(mappedBy = "course", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
private List<Enrollment> enrollments = new ArrayList<>();
\\\

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
\\\	ext
=== TASK 4: ORPHAN REMOVAL VS SAFE SHARED CASCADE ===
Hibernate: delete from employees where id=?
Task 4A Orphan Removed -> Remaining employees in DB: 1

Hibernate: delete from enrollments where id=?
Hibernate: delete from students where id=?
Task 4B Student Deleted -> Surviving Courses in DB: 1
\\\

**Reflection question:**
_What is the difference between \CascadeType.REMOVE\ and \orphanRemoval = true\, and in which situation is each appropriate or dangerous?_

Your answer:
\CascadeType.REMOVE\ deletes child entities only when the parent entity itself is deleted (\entityManager.remove(parent)\), whereas \orphanRemoval = true\ also deletes a child entity whenever it is disconnected/removed from the parent's collection (e.g., \parent.getChildren().remove(child)\). Both are appropriate for strict parent-child compositions where children cannot exist independently (like \Department\ -> \Employee\ or \Order\ -> \OrderLine\), but dangerous on shared references (like \Student\ <-> \Course\ or \Task\ <-> \Tag\) where deleting one side would wipe out shared records referenced by others.

---

## Task 5 — Capstone Milestone 2 — ERD to JPA Entity Model

**Approach / explanation:**
The Capstone Task Tracker domain model was translated into JPA entities: \User\ (1:1 with \UserProfile\), \Project\ (N:1 owned by \User\, 1:N parent of \TaskItem\), and \TaskItem\ (N:M with \Tag\ via a \	ask_tags\ join table). Every association was configured with explicit owning sides (\@JoinColumn\ / \@JoinTable\), \FetchType.LAZY\ by default, and deliberate cascade rules, then verified with a repository persistence smoke test.

**Code / endpoint(s) used (if applicable):**
\\\java
@Entity
@Table(name = "projects")
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String projectName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @OneToMany(mappedBy = "project", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    private List<TaskItem> tasks = new ArrayList<>();
}

@Entity
@Table(name = "tasks")
public class TaskItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;
    private String status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "task_tags",
        joinColumns = @JoinColumn(name = "task_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();
}
\\\

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
| ERD Entity | DB Table | PK | Relationship & Owning Side | FK / Join Table | Fetch & Cascade Justification |
|---|---|---|---|---|---|
| \User\ | \pp_users\ | \id\ | Owns 1:1 with \UserProfile\ | \profile_id\ | \CascadeType.ALL\ (profile belongs exclusively to user) |
| \Project\ | \projects\ | \id\ | Owns N:1 with \User\; Inverse 1:N with \TaskItem\ | \owner_id\ | \LAZY\ owner; \PERSIST, MERGE\ + \orphanRemoval\ on tasks |
| \TaskItem\ | \	asks\ | \id\ | Owns N:1 with \Project\; Owns N:M with \Tag\ | \project_id\, \	ask_tags\ | \LAZY\ fetch; \PERSIST, MERGE\ only on tags (shared lookup) |
| \Tag\ | \	ags\ | \id\ | Inverse/referenced by \TaskItem\ | \	ask_tags.tag_id\ | Independent entity; no cascade remove |

**Smoke Test Output:**
\\\	ext
=== TASK 5: CAPSTONE ERD SMOKE TEST ===
Hibernate: insert into tags (label) values (?)
Hibernate: insert into projects (owner_id, project_name) values (?, ?)
Hibernate: insert into tasks (project_id, status, title) values (?, ?, ?)
Hibernate: insert into task_tags (task_id, tag_id) values (?, ?)
Task 5 Capstone Project Saved! Total Projects: 1
\\\

**Reflection question:**
_For one relationship in your capstone model, state the cardinality, the owning side, where the FK/join table lives, and why you chose that fetch and cascade setting._

Your answer:
In the \TaskItem\–\Tag\ relationship, the cardinality is many-to-many (N:M), and \TaskItem\ is the owning side. The join table \	ask_tags\ lives in the database with foreign key columns \	ask_id\ and \	ag_id\. \FetchType.LAZY\ was chosen so loading a task does not unnecessarily join tags unless accessed, and \cascade = {CascadeType.PERSIST, CascadeType.MERGE}\ (without \CascadeType.REMOVE\) was chosen so saving a task automatically persists new tags while deleting a task never deletes shared \Tag\ rows used by other tasks.

---

## Self-Check

- [x] All Week 9 work on the \week9\ branch (project at branch root, no \week9/\ folder)
- [x] This file completed and renamed \nswers.md\
- [x] Repository link pasted into Moodle (no files uploaded)