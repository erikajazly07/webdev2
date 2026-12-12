package com.webdev2.tasktracker.runner;

import com.webdev2.tasktracker.model.*;
import com.webdev2.tasktracker.repository.*;
import com.webdev2.tasktracker.service.EmployeeExperimentService;
import org.hibernate.LazyInitializationException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class Lab9Runner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ProjectRepository projectRepository;
    private final TagRepository tagRepository;
    private final EmployeeExperimentService experimentService;

    public Lab9Runner(UserRepository userRepository,
                      DepartmentRepository departmentRepository,
                      StudentRepository studentRepository,
                      CourseRepository courseRepository,
                      EnrollmentRepository enrollmentRepository,
                      ProjectRepository projectRepository,
                      TagRepository tagRepository,
                      EmployeeExperimentService experimentService) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.projectRepository = projectRepository;
        this.tagRepository = tagRepository;
        this.experimentService = experimentService;
    }

    @Override
    public void run(String... args) {
        System.out.println("=== TASK 1: 1:1 & 1:N BIDIRECTIONAL MAPPINGS ===");
        User u = new User("erika_admin", "erika@example.com");
        u.setProfile(new UserProfile("CS Student & Spring Developer", "https://example.com/erika.png"));
        userRepository.save(u);

        Department dept = new Department("Software Engineering");
        Employee emp1 = new Employee("Alice Santos");
        Employee emp2 = new Employee("Bob Reyes");
        dept.addEmployee(emp1);
        dept.addEmployee(emp2);
        departmentRepository.save(dept);
        System.out.println("Task 1 Saved Departments count: " + departmentRepository.findAll().size());

        System.out.println("=== TASK 2: N:M ASSOCIATION ENTITY & UNIQUE CONSTRAINT ===");
        Student s1 = studentRepository.save(new Student("Juan Dela Cruz"));
        Course c1 = courseRepository.save(new Course("WEBDEV2", "Enterprise Web Development"));
        enrollmentRepository.save(new Enrollment(s1, c1, LocalDate.now(), "1.25"));
        System.out.println("Task 2 Initial Enrollment Saved.");

        try {
            enrollmentRepository.save(new Enrollment(s1, c1, LocalDate.now(), "1.50"));
        } catch (DataIntegrityViolationException ex) {
            System.out.println("Task 2 Duplicate Rejected as Expected: " + ex.getMostSpecificCause().getMessage());
        }

        System.out.println("=== TASK 3: LAZY VS TRANSACTIONAL VS JOIN FETCH ===");
        Long targetEmpId = emp1.getId();
        try {
            Employee detachedEmp = experimentService.getEmployeeOutsideTx(targetEmpId);
            System.out.println(detachedEmp.getDepartment().getName());
        } catch (LazyInitializationException ex) {
            System.out.println("Task 3 Captured LazyInitializationException: " + ex.getMessage());
        }

        System.out.println("Task 3 Fix A (@Transactional): " + experimentService.getDepartmentNameTransactional(targetEmpId));
        System.out.println("Task 3 Fix B (JOIN FETCH): " + experimentService.getDepartmentNameJoinFetch(targetEmpId));

        System.out.println("=== TASK 4: ORPHAN REMOVAL VS SAFE SHARED CASCADE ===");
        experimentService.removeFirstEmployeeFromDept(dept.getId());
        System.out.println("Task 4A Orphan Removed -> Remaining employees in DB: " + departmentRepository.findById(dept.getId()).orElseThrow().getEmployees().size());

        experimentService.deleteStudent(s1.getId());
        System.out.println("Task 4B Student Deleted -> Surviving Courses in DB: " + courseRepository.count());

        System.out.println("=== TASK 5: CAPSTONE ERD SMOKE TEST ===");
        Tag urgentTag = tagRepository.save(new Tag("URGENT"));
        Project proj = new Project("Capstone Task Tracker", u);
        TaskItem t1 = new TaskItem("Implement JPA Relationships", "DONE");
        t1.getTags().add(urgentTag);
        proj.addTask(t1);
        projectRepository.save(proj);
        System.out.println("Task 5 Capstone Project Saved! Total Projects: " + projectRepository.count());
    }
}