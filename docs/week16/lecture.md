# Week 16 Lecture Reflection: Automated Integration Testing & CI/CD (F4)

## 1. Automated Verification Strategy
Manual API checks verify behavior once, whereas automated integration tests prevent regressions across schema migrations, security filters, and transaction boundaries. In Milestone F4, we implemented `TaskTrackerF4IntegrationTests` using `@SpringBootTest` and `MockMvc` against a live MySQL 8.0 database connected via the least-privilege `tasktracker_app` runtime account.

## 2. Key Technical Insights
- **End-to-End Security & CSRF Regression Coverage:** Automated `MockMvc` tests verify anonymous `401` denial, invalid password `401` rejection, `READER` (`viewer_student`) `403` write restriction, `MANAGER` (`erika_dev`) `403` rejection when `X-CSRF-TOKEN` is omitted, and full `MANAGER` CRUD when authenticated with a valid CSRF token.
- **Transactional Atomicity & Referential Integrity:** Testing `POST /api/tasks/{id}/transfer` with `simulateFailure: true` confirmed that Spring's `@Transactional` boundary rolls back both the task reassignment and the `task_transfers` audit entry. Furthermore, cleanup order confirmed `ON DELETE RESTRICT` on `task_transfers` project foreign keys alongside `ON DELETE CASCADE` from `tasks` to `task_transfers`.
- **Continuous Integration (`.github/workflows/ci.yml`):** Every push or pull request spins up a clean MySQL 8.0 container, replays `schema.sql`, `seed.sql`, `views.sql`, `migration_w14.sql`, and `migration_w15.sql`, provisions `tasktracker_app`, and runs `./mvnw test`.