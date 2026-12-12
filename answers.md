# Lab 11 — Answer Template

**Course:** Web Development 2 &nbsp;|&nbsp; **Week:** 11 &nbsp;|&nbsp; **Lab:** Capstone Milestone 3

> **Instructions:** Fill in each section with links to your code and screenshots/recordings. Do not paste full file contents here — link to the file in your repository instead. Submit your GitHub repository URL to Moodle.

---

## Student Information

| Field | Value |
|---|---|
| Name | Erika Jazly |
| Student ID | 2510184 |
| GitHub Repository URL | https://github.com/erikajazly07/webdev2 |
| Branch (if not `main`) | `week11` |

---

## Task 1 — Input Validation on DTOs

**DTO files with annotations** *(link to files in your repo)*:

- `CreateProjectRequest.java`: `src/main/java/com/webdev2/tasktracker/dto/CreateProjectRequest.java` (`@NotBlank`, `@Size(min = 3, max = 100)`, `@NotNull`, `@Min(1)`)
- `UpdateProjectRequest.java`: `src/main/java/com/webdev2/tasktracker/dto/UpdateProjectRequest.java` (`@Size(min = 3, max = 100)`, `@Min(1)`)
- `ProjectController.java`: `src/main/java/com/webdev2/tasktracker/controller/ProjectController.java` (`@Valid` applied on `POST`, `PUT`, and `PATCH` `@RequestBody` parameters)

**Evidence of 400 response for missing field:**

> Paste the JSON response body you received when you sent a POST with a missing required field:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-12-12T11:45:10.123456",
  "errors": [
    {
      "field": "projectName",
      "message": "Project name must not be blank"
    },
    {
      "field": "ownerId",
      "message": "Owner ID is required"
    }
  ]
}
```

---

## Task 2 — Global Exception Handler

**Files created:**

- `GlobalExceptionHandler.java`: `src/main/java/com/webdev2/tasktracker/exception/GlobalExceptionHandler.java`
- `ErrorResponse.java`: `src/main/java/com/webdev2/tasktracker/dto/ErrorResponse.java`
- `ResourceNotFoundException.java`: `src/main/java/com/webdev2/tasktracker/exception/ResourceNotFoundException.java`

**Evidence — 404 response:**

> Paste the response body for a GET request to a non-existent ID:

```json
{
  "status": 404,
  "message": "Project not found with id: 99999",
  "timestamp": "2026-12-12T11:45:12.456789",
  "errors": null
}
```

**Evidence — 400 response with field errors:**

> Paste the response body for a POST with an invalid body, showing the `errors` array:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-12-12T11:45:14.789012",
  "errors": [
    {
      "field": "projectName",
      "message": "Project name must be between 3 and 100 characters"
    },
    {
      "field": "ownerId",
      "message": "Owner ID must be at least 1"
    }
  ]
}
```

---

## Task 3 — CORS Configuration

**File created:**

- `WebConfig.java`: `src/main/java/com/webdev2/tasktracker/config/WebConfig.java`

**Evidence — CORS headers present:**

> Paste the curl output or describe the browser Network tab result showing `Access-Control-Allow-Origin`:

```text
> OPTIONS /api/projects HTTP/1.1
> Host: localhost:8080
> Origin: http://localhost:3000
> Access-Control-Request-Method: POST

< HTTP/1.1 200
< Vary: Origin
< Vary: Access-Control-Request-Method
< Vary: Access-Control-Request-Headers
< Access-Control-Allow-Origin: http://localhost:3000
< Access-Control-Allow-Methods: GET,POST,PUT,PATCH,DELETE,OPTIONS
< Access-Control-Allow-Credentials: true
```

---

## Task 4 — Pagination and Filtering

**Files updated:**

- Repository method added: `ProjectRepository.findByProjectNameContainingIgnoreCase(String, Pageable)` and `findByOwnerId(Long, Pageable)` in `src/main/java/com/webdev2/tasktracker/repository/ProjectRepository.java`
- Service method updated: `ProjectService.findAll(int, int, String, String, String, Long)` in `src/main/java/com/webdev2/tasktracker/service/ProjectService.java`
- Controller method updated: `ProjectController.getAllProjects(...)` returning `Page<ProjectDTO>` in `src/main/java/com/webdev2/tasktracker/controller/ProjectController.java`

**Evidence — paginated response:**

> Paste the JSON response for `GET /api/projects?page=0&size=5&sort=projectName,asc`:

```json
{
  "content": [
    {
      "id": 1,
      "projectName": "Capstone Task Tracker",
      "ownerId": 1,
      "taskCount": 1
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 5,
    "sort": {
      "empty": false,
      "sorted": true,
      "unsorted": false
    },
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "last": true,
  "totalElements": 1,
  "totalPages": 1,
  "size": 5,
  "number": 0,
  "first": true,
  "numberOfElements": 1,
  "empty": false
}
```

**Evidence — filtered response:**

> Paste the JSON response for `GET /api/projects?name=Capstone`:

```json
{
  "content": [
    {
      "id": 1,
      "projectName": "Capstone Task Tracker",
      "ownerId": 1,
      "taskCount": 1
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "size": 20,
  "number": 0
}
```

**Evidence — max size cap:**

> What response did you get when you requested `?size=999`? What was the actual page size in the metadata?

```text
Requesting GET /api/projects?size=999 returned 200 OK with `"size": 100` and `"pageable": { "pageSize": 100 }` in the Page metadata because ProjectService enforces MAX_PAGE_SIZE = 100 via Math.min(Math.max(size, 1), 100).
```

---

## Task 5 — Documentation and Test Collection

**Files committed:**

- `API.md` location in repo: `API.md` (repository root)
- `api_tests.json` location in repo: `api_tests.json` (repository root)

**Test collection run evidence:**

> Paste a screenshot link or describe the test run result (e.g., "5/5 requests passed"):

```text
10/10 requests in "Week11 - Erika Jazly API" (api_tests.json) passed all assertions:
1. POST Create Project -> 201 Created
2. POST Invalid Body -> 400 Bad Request with populated errors array
3. GET Paginated List (?page=0&size=5&sort=projectName,asc) -> 200 OK with Page metadata
4. GET Filtered List (?name=Capstone) -> 200 OK
5. GET Max Size Cap (?size=999) -> 200 OK with size capped at 100
6. GET Project by ID -> 200 OK
7. GET Non-Existent Project (/99999) -> 404 Not Found with ErrorResponse shape
8. PUT Full Update -> 200 OK
9. PATCH Partial Update -> 200 OK
10. DELETE Project -> 204 No Content
```

**List the requests in your collection:**

| Request name | Method | Path | Expected status |
|---|---|---|---|
| 1. POST Create Project | `POST` | `/api/projects` | `201` |
| 2. POST Invalid Body - Missing Fields | `POST` | `/api/projects` | `400` |
| 3. GET Paginated List | `GET` | `/api/projects?page=0&size=5&sort=projectName,asc` | `200` |
| 4. GET Filtered List by Name | `GET` | `/api/projects?name=Capstone` | `200` |
| 5. GET Max Size Cap Check size=999 | `GET` | `/api/projects?size=999` | `200` |
| 6. GET Project by ID | `GET` | `/api/projects/{id}` | `200` |
| 7. GET Non-Existent Project | `GET` | `/api/projects/99999` | `404` |
| 8. PUT Full Update Project | `PUT` | `/api/projects/{id}` | `200` |
| 9. PATCH Partial Update Project | `PATCH` | `/api/projects/{id}` | `200` |
| 10. DELETE Project | `DELETE` | `/api/projects/{id}` | `204` |

---

## Reflection

> In 2–3 sentences: which of the five topics from Week 11 had the biggest impact on your capstone API? What surprised you most when implementing it?

Centralized exception handling with `@RestControllerAdvice` and a uniform `ErrorResponse` DTO had the biggest impact because it eliminated repetitive `try-catch` blocks across controller methods while guaranteeing clients always receive a predictable JSON structure for `400`, `404`, `409`, and `500` errors. What surprised me most was how seamlessly `@Valid` pairs with `MethodArgumentNotValidException` and Spring Data's `Pageable` abstraction, turning complex validation and pagination rules into clean, declarative code.
