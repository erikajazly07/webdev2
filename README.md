# WEBDEV2 Capstone - Full-Stack Task Tracker (week17)

Spring Boot 3.3.5 + MySQL 8.0 Task Tracker with RBAC (MANAGER/READER), BCrypt auth, CSRF token rotation, atomic @Transactional transfers, HTTP security headers (CSP, X-Frame-Options, nosniff, Referrer-Policy), and VIA_DTO pagination.

## Companion Database Repository (INFOMAN1)
- https://github.com/erikajazly07/infoman1 (week13/ through week17/)

## Setup
1. Replay infoman1 SQL files: week13/schema.sql, seed.sql, views.sql, week14/migration_w14.sql, week15/migration_w15.sql, week15/access_control.sql.
2. Set env vars (see .env.example): DB_URL, DB_USERNAME=tasktracker_app, DB_PASSWORD=<local_password>.
3. Run tests: .\mvnw.cmd test
4. Start app: .\mvnw.cmd spring-boot:run (http://localhost:8080)

## Evaluation Accounts
- MANAGER: erika_dev / TaskPass#2026
- READER: viewer_student / TaskPass#2026
