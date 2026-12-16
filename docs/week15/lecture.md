# Week 15 Lecture Reflection: Authentication, Authorization & CSRF Protection (F3)

## 1. Security Threat Model & Architecture
In Week 14, all `/api/**` endpoints accepted anonymous requests and relied on a privileged database account. In Week 15 (Milestone F3), the Task Tracker application enforces defense-in-depth across three layers:
1. **Authentication (`BCrypt` + Stateful Session):** Users authenticate via `POST /api/auth/login` against `app_users` using `BCryptPasswordEncoder` hashes (`AppUserDetailsService`). Authenticated sessions issue an `HttpOnly`, `SameSite=Lax` `JSESSIONID` cookie.
2. **Role-Based Access Control (RBAC):** `SecurityConfig` enforces server-side authorization rules:
   - Anonymous visitors are denied (`401 Unauthorized`) on `/api/projects/**`, `/api/tasks/**`, and `/api/users`.
   - `ROLE_READER` (`viewer_student`) can execute `GET` read endpoints (`200 OK`) but is blocked (`403 Forbidden`) from all state-changing `POST`, `PUT`, `PATCH`, and `DELETE` requests.
   - `ROLE_MANAGER` (`erika_dev`, `marco_ui`, `claire_qa`) can execute both read and write operations, including atomic `@Transactional` task transfers.
3. **CSRF Protection (`X-CSRF-TOKEN`):** Because session cookies are automatically sent by browsers, every state-changing request (`POST`, `PUT`, `PATCH`, `DELETE`) requires a valid session-bound CSRF token in the `X-CSRF-TOKEN` header (`HttpSessionCsrfTokenRepository`). On login, `AuthController` rotates and saves a fresh CSRF token into the authenticated session.

## 2. Reflection
Adding explicit CSRF token rotation inside `AuthController.login()` resolved a subtle Spring Security 6 behavior where manual session authentication without token rotation allowed a mutating request without `X-CSRF-TOKEN`. Re-running the 8-scenario verification suite confirmed `403 Forbidden` when `X-CSRF-TOKEN` is omitted, ensuring browser-based session security works end-to-end.