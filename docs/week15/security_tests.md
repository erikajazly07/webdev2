# Week 15 Security & Authorization Verification Matrix (F3)

All tests below were executed against the live Spring Boot 3.3.5 application connected to `task_tracker_w13` as the restricted MySQL account `tasktracker_app` (`spring.jpa.hibernate.ddl-auto=validate`). Full raw capture is saved in `docs/week15/evidence/security_verification.txt`.

| # | Scenario | Endpoint & Method | Role / Auth State | CSRF Header | Expected | Actual |
|---|---|---|---|---|---|---|
| 1 | Unauthenticated protected read | `GET /api/projects` | Anonymous | None | `401 Unauthorized` | `HTTP 401` |
| 2 | Invalid login credentials | `POST /api/auth/login` | Anonymous (wrong password) | Valid | `401 Unauthorized` | `HTTP 401` |
| 3 | Valid READER sign-in | `POST /api/auth/login` | `viewer_student` (`READER`) | Valid | `200 OK` | `HTTP 200` |
| 4 | Permitted READER read | `GET /api/projects` | `READER` session | N/A | `200 OK` | `HTTP 200` |
| 5 | Denied READER mutation | `POST /api/projects` | `READER` session | Valid | `403 Forbidden` | `HTTP 403` |
| 6 | Missing CSRF mutation blocked | `POST /api/projects` | `MANAGER` (`erika_dev`) | Missing | `403 Forbidden` | `HTTP 403` |
| 7 | Authorized MANAGER CRUD | `POST` + `DELETE /api/projects` | `MANAGER` (`erika_dev`) | Valid | `201` -> `204` | `HTTP 201` -> `HTTP 204` |
| 8 | Session invalidation on logout | `POST /api/auth/logout` -> `GET` | `MANAGER` -> Logged out | Valid | `200` -> `401` | `HTTP 200` -> `HTTP 401` |