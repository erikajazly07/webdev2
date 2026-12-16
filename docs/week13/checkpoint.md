# WEBDEV2 Week 13 (F1) â€” Checkpoint Report

- **Runtime Versions:** Java `17`, Spring Boot `3.3.5`, MySQL `8.0+` (Port `3307`)
- **Submitted Branch:** `week13` (`https://github.com/erikajazly07/webdev2/tree/week13`)
- **Shared INFOMAN1 Folder:** `https://github.com/erikajazly07/infoman1/tree/main/week13`

## Setup & Run
1. Execute `infoman1/week13/schema.sql`, `seed.sql`, and `views.sql` in MySQL (port `3307`).
2. Run `./mvnw spring-boot:run "-Dspring-boot.run.main-class=com.webdev2.tasktracker.TaskTrackerApplication"` in `webdev2` (`week13`).
3. Open `http://localhost:8080/index.html`.

## Feature-to-Test Mapping
| Req ID | Feature | Test & Expected Result | Evidence |
| :--- | :--- | :--- | :--- |
| `REQ-01` | Paginated project list (`GET /api/projects`) | Renders 4 seeded projects with owner ID & task count | `docs/week13/evidence/01_list_view.png` |
| `REQ-02` | Substring search (`?name=Capstone`) | Filters list to matching project | `docs/week13/evidence/01_list_view.png` |
| `REQ-03` | Safe empty filter (`?name=UnknownXYZ`) | `200 OK` (`content: []`) displays empty banner | `docs/week13/evidence/03_empty_state.png` |
| `REQ-04` | Project detail + related tasks (`/api/projects/1`, `/api/tasks?projectId=1`) | Inspecting `#1` shows project fields & 3 tasks | `docs/week13/evidence/04_detail_and_tasks.png` |
| `REQ-05` | Missing ID error handling (`/api/projects/999`) | `404 Not Found` displays red error banner | `docs/week13/evidence/05_not_found_404.png` |
| `REQ-06` | SQL / API / UI cross-check | `taskCount: 3` matches `vw_project_task_summary` | `infoman1/week13/evidence/mysql_verification_output.txt` |