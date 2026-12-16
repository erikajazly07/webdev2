# WEBDEV2 Week 14 (F2) — Full-Stack Browser CRUD & Transactional Workflows

## 1. End-to-End CRUD Lifecycle & HTTP Contracts
In Week 14 (`week14`), the Task Tracker evolves from a read-only dashboard into a complete persisted CRUD web application over two principal resources (**Projects** and **Tasks**) plus an atomic multi-record **Task Transfer** workflow:

| Operation | Endpoint | Request Contract | Success Status | Error Statuses |
| :--- | :--- | :--- | :--- | :--- |
| **Create Project** | `POST /api/projects` | `{ projectName, ownerId }` (`@Valid`) | `201 Created` + `Location` | `400` validation, `404` owner, `409` duplicate name |
| **Update Project** | `PUT / PATCH /api/projects/{id}` | `{ projectName, ownerId }` | `200 OK` | `400` invalid fields, `404` missing ID, `409` duplicate |
| **Delete Project** | `DELETE /api/projects/{id}` | Path `{id}` | `204 No Content` | `404` missing ID, `409 Conflict` if tasks exist |
| **Create Task** | `POST /api/tasks` | `{ title, status, projectId }` | `201 Created` + `Location` | `400` invalid status/title, `404` missing project |
| **Update Task** | `PUT / PATCH /api/tasks/{id}` | `{ title, status, projectId }` | `200 OK` | `400` validation, `404` missing task/project |
| **Delete Task** | `DELETE /api/tasks/{id}` | Path `{id}` | `204 No Content` | `404` missing task ID |
| **Atomic Transfer** | `POST /api/tasks/{id}/transfer` | `{ targetProjectId, note, markInProgress, simulateFailure }` | `200 OK` (`TaskTransferResponse`) | `404` missing ID, `409` same project or `DONE` task, `500` rolled back |

## 2. Browser State Synchronization & Defensive Fetch Handling
The Vanilla JS client (`src/main/resources/static/app.js`) centralizes all HTTP traffic in an async `request(path, options)` helper:
- **Empty-Body Safety (`204 No Content`):** Checks `response.status === 204` and `content-type` before calling `response.json()`, avoiding JSON parse exceptions on empty delete responses.
- **Structured Error Rendering:** Extracts `message` and `fieldErrors[]` from `GlobalExceptionHandler`'s `ErrorResponse` JSON and renders messages via `textContent` (preventing XSS) while keeping user form inputs intact so validation or `409 Conflict` errors can be corrected without retyping.
- **Duplicate-Submit Protection & Pagination Recovery:** Disables submit buttons while a mutation is in flight (`finally` restores button state) and automatically steps back a page (`state.page -= 1`) if deleting the final record on a page leaves that page empty.

## 3. Multi-Record Transactional Boundary (`@Transactional`)
`TaskItemRestService.transferTask` executes a real domain workflow across three tables (`projects`, `tasks`, `task_transfers`) inside one Spring `@Transactional` boundary:
1. Acquires pessimistic write locks (`SELECT ... FOR UPDATE`) on source and target `projects` in ascending ID order to prevent deadlocks.
2. Reassigns `task.project` and updates `task.status` (`saveAndFlush`).
3. Inserts an immutable `TaskTransfer` audit record (`saveAndFlush`). If any exception occurs after the first write (tested via `simulateFailure: true`), Spring rolls back the database transaction completely.