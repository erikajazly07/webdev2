# WEBDEV2 Week 18 — Architecture, Security & Defense Rationale

## 1. Architecture & Request Data Flow
Requests flow from the vanilla HTML/CSS/JS frontend via `fetch()` to Spring Boot `@RestController` endpoints, passing through DTOs and Jakarta Validation before reaching `@Service` business logic and Spring Data JPA repositories backed by MySQL (`task_tracker_w13`). Entities retained in the final capstone schema are: `Project`, `Tag`, `TaskItem`, `TaskTransfer`, `User`, and `UserProfile`.

## 2. Security, Roles & CSRF Rationale
- Passwords are stored using adaptive hashing (BCrypt).
- Session-based authentication enforces backend role checks and ownership boundaries on protected endpoints.
- CSRF protection is enabled for browser mutations (missing-token requests are rejected; valid-token authenticated requests succeed).
- Runtime database access uses a restricted MySQL identity rather than `root`.

## 3. Business Rules & Transaction Boundary
Multi-record workflows (such as task transfers recorded in `TaskTransfer`) run inside `@Transactional` service boundaries. If a post-write failure occurs after the first mutation, the transaction rolls back completely so no partial state persists in MySQL.

## 4. Testing Limitations & Release Tradeoff
- Automated integration tests run against MySQL in GitHub Actions (`WEBDEV2 + INFOMAN1 CI Verification (F4)`), verifying security, RBAC, CSRF, and transactional rollback.
- **Limitation:** Local deployment uses packaged JAR / Maven runtime rather than public cloud hosting; fictional seed data is used throughout.

## 5. Root-Cause Diagnosis (Fixed Defect)
During Week 17 CI verification, the `integration-test` job failed with `Schema-validation: missing table [pet]` because legacy lab entity files (`Course`, `Department`, `Employee`, `Enrollment`, `Student`, and `Pet`) remained in the source tree while Hibernate schema validation checked against `task_tracker_w13`. Removing the legacy entities, repositories, services, and controllers (completed in commit `b96a697`) resolved the mismatch and turned the CI pipeline green (1m 18s).
