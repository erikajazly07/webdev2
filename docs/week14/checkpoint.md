# WEBDEV2 Week 14 (F2) - Checkpoint Report

- **Runtime Versions:** Java 17, Spring Boot 3.3.5, MySQL 8.0+ (Port 3307)
- **Submitted Branch:** week14 (https://github.com/erikajazly07/webdev2/tree/week14)
- **Shared INFOMAN1 Folder:** https://github.com/erikajazly07/infoman1/tree/main/week14

## Setup & Run Instructions
1. Ensure MySQL (port 3307) has infoman1/week13/schema.sql, infoman1/week13/seed.sql, and infoman1/week14/migration_w14.sql applied.
2. Start the backend on branch week14: .\mvnw.cmd spring-boot:run -Dspring-boot.run.main-class=com.webdev2.tasktracker.TaskTrackerApplication
3. Open http://localhost:8080/index.html in a browser.

## Feature-to-Test-to-Evidence Mapping
| Req ID | Feature & Endpoint | Test Case & Expected Result | Evidence |
| :--- | :--- | :--- | :--- |
| F2-01 | Create Project (POST /api/projects) | Valid payload returns 201 Created + Location, persists across reload | docs/week14/evidence/api_e2e_verification.txt |
| F2-02 | Update Project (PUT / PATCH /api/projects/{id}) | Updates project name & owner, returns 200 OK | docs/week14/evidence/api_e2e_verification.txt |
| F2-03 | Delete Policy (DELETE /api/projects/{id}) | Deleting project #1 (has tasks) returns 409 Conflict; empty project returns 204 | docs/week14/evidence/api_e2e_verification.txt |
| F2-04 | Create & Update Task (POST, PUT, PATCH /api/tasks) | Creates task (201), updates (200), rejects invalid payload (400) | docs/week14/evidence/api_e2e_verification.txt |
| F2-05 | Delete Task (DELETE /api/tasks/{id}) | Deletes task (204 No Content); subsequent GET returns 404 Not Found | docs/week14/evidence/api_e2e_verification.txt |
| F2-06 | Atomic Transfer Commit (POST /api/tasks/{id}/transfer) | Transfers task (200 OK), updates tasks AND inserts task_transfers audit row | infoman1/week14/evidence/app_tx_verification.txt |
| F2-07 | Atomic Transfer Rollback (simulateFailure: true) | Post-write exception rolls back tasks update; zero new rows in task_transfers | infoman1/week14/evidence/app_tx_verification.txt |
