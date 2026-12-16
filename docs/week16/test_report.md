# Week 16 Automated Integration Test Report (F4)

- **Test Suite:** `com.webdev2.tasktracker.TaskTrackerF4IntegrationTests`
- **Runtime Database Account:** `tasktracker_app` (`spring.jpa.hibernate.ddl-auto=validate`)
- **CI Pipeline:** `.github/workflows/ci.yml` (MySQL 8.0 service container + JDK 17)
- **Raw Maven Evidence:** `docs/week16/evidence/mvn_test_output.txt`

| # | Test Method | Verified Behavior | Result |
|---|---|---|---|
| 1 | `anonymousProtectedReadReturns401` | Unauthenticated `GET /api/projects` returns `401 Unauthorized` | PASS |
| 2 | `invalidCredentialsReturn401` | Bad password on `POST /api/auth/login` returns `401 Unauthorized` | PASS |
| 3 | `readerCanReadButCannotMutateEvenWithValidCsrf` | `READER` reads `200 OK` but `POST /api/projects` returns `403 Forbidden` | PASS |
| 4 | `managerMutationWithoutCsrfTokenReturns403` | `MANAGER` `POST /api/projects` without `X-CSRF-TOKEN` returns `403 Forbidden` | PASS |
| 5 | `managerFullCrudAndAtomicTransferRollbackAndCommit` | Full project/task CRUD, atomic rollback on simulated failure, atomic commit on valid transfer, and FK-ordered cleanup (`204 No Content`) | PASS |