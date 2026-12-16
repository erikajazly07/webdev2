# Week 15 Checkpoint: Authenticated Full-Stack Task Tracker (F3)

- **Branch:** `week15` (created from intact `week14` baseline)
- **Database Runtime Identity:** `tasktracker_app` via environment variables (`DB_USERNAME`, `DB_PASSWORD`), with `spring.jpa.hibernate.ddl-auto=validate`
- **Local Test Accounts (Documented for Instructor Evaluation):**
  - Manager account: `erika_dev` (Role: `MANAGER`)
  - Reader account: `viewer_student` (Role: `READER`)
  - Note: Passwords are stored exclusively as `BCrypt` hashes in `app_users.password_hash`; plaintext credentials are never committed to source control.
- **Verification Status:** All 8 authentication, RBAC (`READER` vs. `MANAGER`), CSRF enforcement, and session logout scenarios verified (`docs/week15/evidence/security_verification.txt`).