# Task Tracker REST API Documentation

Base URL: `http://localhost:8080/api/projects`

All endpoints accept and return `application/json`. Errors follow a standardized `ErrorResponse` payload:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-12-12T11:30:00",
  "errors": [
    {
      "field": "projectName",
      "message": "Project name must not be blank"
    }
  ]
}
```

---

## 1. List All Projects (Paginated & Filtered)

- **Method & Path:** `GET /api/projects`
- **Description:** Returns a paginated, sorted, and optionally filtered page of projects.
- **Query Parameters:**
  - `page` (integer, optional, default `0`) — Zero-based page index.
  - `size` (integer, optional, default `20`, max `100`) — Number of items per page; values above `100` are capped at `100`.
  - `sort` (string, optional, default `id`) — Field name to sort by (also supports `field,direction` format such as `projectName,asc`).
  - `direction` (string, optional, default `asc`) — Sort direction (`asc` or `desc`).
  - `name` (string, optional) — Case-insensitive substring filter on `projectName`.
  - `ownerId` (long, optional) — Filter projects belonging to a specific `ownerId`.
- **Response Codes:**
  - `200 OK` — Paginated `Page<ProjectDTO>` returned (empty `content` array if no matches).
- **Example Request:**
  `GET /api/projects?page=0&size=5&sort=projectName,asc&name=Capstone`
- **Example Response (`200 OK`):**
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
      "pageSize": 5
    },
    "totalElements": 1,
    "totalPages": 1,
    "size": 5,
    "number": 0
  }
  ```

---

## 2. Get Project by ID

- **Method & Path:** `GET /api/projects/{id}`
- **Description:** Retrieves a single project by its unique numeric identifier.
- **Path Parameters:**
  - `id` (long, required) — Unique project ID.
- **Response Codes:**
  - `200 OK` — Project found and returned.
  - `404 Not Found` — No project exists with the given ID (`ErrorResponse`).
- **Example Request:**
  `GET /api/projects/1`
- **Example Response (`200 OK`):**
  ```json
  {
    "id": 1,
    "projectName": "Capstone Task Tracker",
    "ownerId": 1,
    "taskCount": 1
  }
  ```

---

## 3. Create a New Project

- **Method & Path:** `POST /api/projects`
- **Description:** Creates a new project linked to an existing owner and returns its `Location` URI.
- **Request Body (`CreateProjectRequest`):**
  - `projectName` (string, required) — Must not be blank; length between `3` and `100` characters; must be unique.
  - `ownerId` (long, required) — Must not be null; minimum value `1`; must reference an existing user.
- **Response Codes:**
  - `201 Created` — Project created; `Location` header set to `/api/projects/{id}`.
  - `400 Bad Request` — Validation constraint failed (`ErrorResponse` with `errors` array).
  - `404 Not Found` — Referenced `ownerId` does not exist (`ErrorResponse`).
  - `409 Conflict` — A project with the same `projectName` already exists (`ErrorResponse`).
- **Example Request:**
  ```json
  {
    "projectName": "WebDev2 Milestone 3 Portal",
    "ownerId": 1
  }
  ```
- **Example Response (`201 Created`):**
  ```json
  {
    "id": 2,
    "projectName": "WebDev2 Milestone 3 Portal",
    "ownerId": 1,
    "taskCount": 0
  }
  ```

---

## 4. Full Update Project (Replace)

- **Method & Path:** `PUT /api/projects/{id}`
- **Description:** Replaces all updatable fields of an existing project.
- **Path Parameters:**
  - `id` (long, required) — Unique project ID.
- **Request Body (`UpdateProjectRequest`):**
  - `projectName` (string, required for PUT) — Length between `3` and `100` characters.
  - `ownerId` (long, required for PUT) — Minimum value `1`.
- **Response Codes:**
  - `200 OK` — Project updated and returned.
  - `400 Bad Request` — Missing required PUT fields or validation failure (`ErrorResponse`).
  - `404 Not Found` — Project ID or `ownerId` not found (`ErrorResponse`).
  - `409 Conflict` — Updated `projectName` conflicts with another existing project (`ErrorResponse`).
- **Example Request:**
  ```json
  {
    "projectName": "WebDev2 Milestone 3 Portal v2",
    "ownerId": 1
  }
  ```
- **Example Response (`200 OK`):**
  ```json
  {
    "id": 2,
    "projectName": "WebDev2 Milestone 3 Portal v2",
    "ownerId": 1,
    "taskCount": 0
  }
  ```

---

## 5. Partial Update Project

- **Method & Path:** `PATCH /api/projects/{id}`
- **Description:** Updates only the non-null fields provided in the request payload.
- **Path Parameters:**
  - `id` (long, required) — Unique project ID.
- **Request Body (`UpdateProjectRequest`):**
  - `projectName` (string, optional) — Length between `3` and `100` characters if provided.
  - `ownerId` (long, optional) — Minimum value `1` if provided.
- **Response Codes:**
  - `200 OK` — Project patched and returned.
  - `400 Bad Request` — Field validation constraint failed (`ErrorResponse`).
  - `404 Not Found` — Project ID or `ownerId` not found (`ErrorResponse`).
  - `409 Conflict` — Updated `projectName` conflicts with another existing project (`ErrorResponse`).
- **Example Request:**
  ```json
  {
    "projectName": "WebDev2 Final Release"
  }
  ```
- **Example Response (`200 OK`):**
  ```json
  {
    "id": 2,
    "projectName": "WebDev2 Final Release",
    "ownerId": 1,
    "taskCount": 0
  }
  ```

---

## 6. Delete Project

- **Method & Path:** `DELETE /api/projects/{id}`
- **Description:** Deletes an existing project by ID.
- **Path Parameters:**
  - `id` (long, required) — Unique project ID.
- **Response Codes:**
  - `204 No Content` — Project deleted successfully (empty body).
  - `404 Not Found` — Project ID does not exist (`ErrorResponse`).
- **Example Request:**
  `DELETE /api/projects/2`
