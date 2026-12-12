# WEBDEV2 — Week 10 Lab Answers

Name: Erika Jazly
Student ID: 2510184
GitHub repo: https://github.com/erikajazly07/webdev2
Date submitted: 2026-12-12

---

## Task 1 — URL Design & Controller Skeleton

**URL Design Table (Primary Capstone Resource: `Project` at `/api/projects`):**

| Operation | HTTP Method | URL Path | Request Body | Success Status | Error Status(es) |
|---|---|---|---|---|---|
| List all projects | `GET` | `/api/projects` | None | `200 OK` (`[]` if empty) | — |
| Get project by ID | `GET` | `/api/projects/{id}` | None | `200 OK` | `404 Not Found` |
| Create new project | `POST` | `/api/projects` | `CreateProjectRequest` | `201 Created` + `Location` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| Full update (replace) | `PUT` | `/api/projects/{id}` | `UpdateProjectRequest` | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| Partial update | `PATCH` | `/api/projects/{id}` | `UpdateProjectRequest` | `200 OK` | `404 Not Found`, `409 Conflict` |
| Delete project | `DELETE` | `/api/projects/{id}` | None | `204 No Content` | `404 Not Found` |

**Controller Skeleton Code:**
```java
@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    @GetMapping public List<ProjectDTO> getAllProjects() { ... }
    @GetMapping("/{id}") public ResponseEntity<ProjectDTO> getProjectById(@PathVariable Long id) { ... }
    @PostMapping public ResponseEntity<?> createProject(@RequestBody CreateProjectRequest request) { ... }
    @PutMapping("/{id}") public ResponseEntity<?> updateProject(@PathVariable Long id, @RequestBody UpdateProjectRequest request) { ... }
    @PatchMapping("/{id}") public ResponseEntity<?> patchProject(@PathVariable Long id, @RequestBody UpdateProjectRequest request) { ... }
    @DeleteMapping("/{id}") public ResponseEntity<Void> deleteProject(@PathVariable Long id) { ... }
}
```

---

## Task 2 — GET Endpoints — List & Get by ID

**DTO & Service Mapping (`ProjectDTO` & `toDTO`):**
```java
public class ProjectDTO {
    private Long id;
    private String projectName;
    private Long ownerId;
    private int taskCount;
    // constructors, getters, setters
}

public ProjectDTO toDTO(Project p) {
    Long ownerId = (p.getOwner() != null) ? p.getOwner().getId() : null;
    int taskCount = (p.getTasks() != null) ? p.getTasks().size() : 0;
    return new ProjectDTO(p.getId(), p.getProjectName(), ownerId, taskCount);
}
```

**Sample Responses:**
- `GET /api/projects` -> `200 OK`:
  ```json
  [{"id":1,"projectName":"Capstone Task Tracker","ownerId":1,"taskCount":1}]
  ```
- `GET /api/projects/1` -> `200 OK`:
  ```json
  {"id":1,"projectName":"Capstone Task Tracker","ownerId":1,"taskCount":1}
  ```
- `GET /api/projects/999` -> `404 Not Found` (empty body)

---

## Task 3 — POST Endpoint — Create with 201 + Location

**Request DTO & Controller Code:**
```java
public class CreateProjectRequest {
    private String projectName;
    private Long ownerId;
}

@PostMapping
public ResponseEntity<?> createProject(@RequestBody CreateProjectRequest request) {
    ProjectDTO created = projectService.create(request);
    URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.getId())
            .toUri();
    return ResponseEntity.created(location).body(created);
}
```

**Sample Response (`POST /api/projects`):**
- **Status:** `201 Created`
- **Header:** `Location: http://localhost:8080/api/projects/2`
- **Body:**
  ```json
  {"id":2,"projectName":"Mobile Companion App","ownerId":1,"taskCount":0}
  ```

---

## Task 4 — PUT, PATCH & DELETE

**Request DTO & Endpoints Summary:**
- `PUT /api/projects/2` with `{"projectName":"Mobile Companion App v2","ownerId":1}` -> `200 OK` (replaces all updatable fields).
- `PATCH /api/projects/2` with `{"projectName":"Mobile App Final"}` -> `200 OK` (updates only `projectName`, leaving `ownerId: 1` untouched).
- `DELETE /api/projects/2` (1st call) -> `204 No Content`.
- `DELETE /api/projects/2` (2nd call) -> `404 Not Found` (idempotent; no unhandled exception).

---

## Task 5 — Full DTO Layer Audit + Capstone Milestone 3

**DTO Layer Audit (Classes used in Controller signatures — zero JPA entities exposed):**
1. `ProjectDTO` (Response DTO)
2. `CreateProjectRequest` (POST Request DTO)
3. `UpdateProjectRequest` (PUT/PATCH Request DTO)

**409 Conflict Scenario:**
- **Request:** `POST /api/projects` with `{"projectName":"Capstone Task Tracker","ownerId":1}` (duplicate `projectName`).
- **Response:** `409 Conflict` with body `"Project name already exists: Capstone Task Tracker"`.

**Milestone 3 Smoke-Check Verification:**
1. `POST /api/projects` -> `201 Created` with `Location` header
2. `GET /api/projects/{newId}` -> `200 OK`
3. `PUT /api/projects/{newId}` -> `200 OK`
4. `PATCH /api/projects/{newId}` -> `200 OK` (partial update verified)
5. `DELETE /api/projects/{newId}` -> `204 No Content`
6. `GET /api/projects/{newId}` -> `404 Not Found`

---

## Self-Check

- [x] All Week 10 work on the `week10` branch (project at branch root, no `week10/` folder)
- [x] `answers.md` completed at the branch root
- [x] Repository link pasted into Moodle (no files uploaded)
