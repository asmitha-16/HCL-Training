# Mock 6 — Spring Security & JWT Lab

Runnable Spring Boot 3.5 + Spring Security lab implementing Module 6 exercises:

- **Public Endpoint (`permitAll`):** `GET /api/public/health`
- **Login Endpoint (issues JWT):** `POST /api/auth/login`
- **Authenticated Endpoint:** `GET /api/profile`
- **Role-Restricted Endpoints (`STUDENT` vs `ADMIN`):**
  - `GET /api/student/dashboard` (`STUDENT` or `ADMIN`)
  - `GET /api/admin/audit` (`ADMIN` only)

## Demo Credentials (In-Memory BCrypt Users)

| Username | Password | Role |
|---|---|---|
| `student1` | `StudentPass@123` | `STUDENT` |
| `admin1` | `AdminPass@123` | `ADMIN` |

## Run Tests

```bash
mvn clean test
```
