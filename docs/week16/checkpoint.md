# Week 16 Checkpoint: Automated Test Suite & CI/CD Pipeline (F4)

- **Branch:** `week16` (branched from intact `week15`)
- **CI Workflow:** `.github/workflows/ci.yml` replays all `infoman1` DDL/seed/migration scripts on MySQL 8.0 and runs `./mvnw test` as `tasktracker_app`.
- **Automated Test Execution:** 5/5 JUnit 5 + Spring Security MockMvc integration tests passing (`docs/week16/evidence/mvn_test_output.txt`).