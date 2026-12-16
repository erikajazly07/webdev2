# WEBDEV2 Week 13 (F1) â€” Connect the Vanilla JS Frontend

## 1. Baseline Audit
- Preserved `ProjectController` (`/api/projects`), `ProjectService`, and `GlobalExceptionHandler` from `week11`.
- Switched `application.properties` to shared MySQL database `task_tracker_w13` (port `3307`) with `spring.jpa.hibernate.ddl-auto=validate`.
- Added `TaskItemRestController` (`/api/tasks`), `TaskItemRestService`, and `TaskItemDTO` to expose tasks cleanly without lazy-loading issues.
- Added Vanilla HTML/CSS/JS frontend (`src/main/resources/static/index.html`, `styles.css`, `config.js`, `app.js`).

## 2. Architecture & Data Flow
`Browser (index.html + app.js)` --HTTP JSON--> `Spring Boot REST Controllers` -> `@Transactional Services (DTO mapping)` -> `JPA Repositories` --JDBC (3307)--> `MySQL (task_tracker_w13)`

## 3. Endpoint Contract Table
| Method & Path | Parameters | Success (`200 OK`) | Error |
| :--- | :--- | :--- | :--- |
| `GET /api/projects` | `page`, `size`, `sort`, `name`, `ownerId` | `Page<ProjectDTO>` (`content: [...]`, `totalElements`, `totalPages`) | `400 Bad Request` (`ErrorResponse`) |
| `GET /api/projects/{id}` | Path `id` | `ProjectDTO` (`id`, `projectName`, `ownerId`, `taskCount`) | `404 Not Found` (`ErrorResponse`) |
| `GET /api/tasks` | `page`, `size`, `projectId`, `status` | `Page<TaskItemDTO>` (`content: [...]`) | `400 Bad Request` (`ErrorResponse`) |
| `GET /api/tasks/{id}` | Path `id` | `TaskItemDTO` | `404 Not Found` (`ErrorResponse`) |

## 4. Origins, CORS & DTO Boundaries
- Serving from `http://localhost:8080/index.html` is same-origin; `WebConfig.java` explicitly permits `http://localhost:8080`, `http://localhost:5500`, and `http://localhost:3000` without `mode: "no-cors"`.
- `config.js` contains only `API_BASE` (zero database secrets).

## 5. DevTools Network Diagnosis
- Requesting `/api/projects/999` returns HTTP `404 Not Found` JSON, rendered safely via `textContent` in the red error banner. Searching `"UnknownXYZ"` returns HTTP `200 OK` with `content: []`, handled cleanly as an empty filter state.