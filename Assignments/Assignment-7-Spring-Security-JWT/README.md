# Assignment 7 — Spring Security and JWT

- **Assignment Number:** Assignment 7
- **Student Details:** Asmitha B (`asmitha-16`)
- **Repository:** [`https://github.com/asmitha-16/HCL-Training`](https://github.com/asmitha-16/HCL-Training)
- **Tech Stack:** Java 17+, Spring Boot 3.5.16, Spring Security 6, HMAC-SHA256 (`HS256`) JWT, Maven, JUnit 5, MockMvc

---

## Problem Statement Coverage

| # | Requirement | Delivered Artifact |
|---|---|---|
| 1 | Draw and explain the login-to-protected-request flow for a token-based application | [`docs/SECURITY_FLOW.md`](docs/SECURITY_FLOW.md) (Mermaid sequence diagram + ASCII flow + explanation) |
| 2 | Configure one public endpoint and at least two protected endpoints | `GET /api/public/health` (public), `POST /api/auth/login` (public), `GET /api/protected/profile`, `GET /api/students/dashboard`, `GET /api/admin/users`, `GET /api/admin/overview` |
| 3 | Implement role-based authorization for two roles (`ADMIN` and `STUDENT`) | [`SecurityConfig.java`](src/main/java/com/hcl/assignment7/security/config/SecurityConfig.java) (URL rules) + [`CampusPortalController.java`](src/main/java/com/hcl/assignment7/security/controller/CampusPortalController.java) (`@PreAuthorize`) |
| 4 | Explain token expiry, signature validation, and refresh-token risks | [`docs/JWT_SECURITY_CONCEPTS.md`](docs/JWT_SECURITY_CONCEPTS.md) |
| 5 | Review a sample security configuration and list ≥ 5 weaknesses / missing controls | [`docs/SECURITY_REVIEW_CHECKLIST.md`](docs/SECURITY_REVIEW_CHECKLIST.md) (8 findings + checklist) |
| — | Endpoint test evidence (using test credentials only) | [`docs/endpoint-test-evidence.txt`](docs/endpoint-test-evidence.txt) |

---

## Test Credentials (Test Only)

> **Warning:** These credentials are strictly for local assignment/demo testing and are hashed in memory with `BCryptPasswordEncoder(12)` at startup. They can be overridden via environment variables (`TEST_STUDENT_USER`, `TEST_STUDENT_PASSWORD`, `TEST_ADMIN_USER`, `TEST_ADMIN_PASSWORD`, `JWT_SECRET`).

| Username | Password | Role |
|---|---|---|
| `student.test` | `StudentTest#2026` | `ROLE_STUDENT` |
| `admin.test` | `AdminTest#2026` | `ROLE_ADMIN` |

---

## Endpoint Access Matrix

| Method & Endpoint | Public | `ROLE_STUDENT` | `ROLE_ADMIN` | Missing / Invalid / Expired JWT |
|---|---|---|---|---|
| `GET /api/public/health` | `200 OK` | `200 OK` | `200 OK` | `200 OK` |
| `POST /api/auth/login` | `200 OK` (valid creds) / `401` / `400` | — | — | — |
| `GET /api/protected/profile` | — | `200 OK` | `200 OK` | `401 Unauthorized` |
| `GET /api/students/dashboard` | — | `200 OK` | `200 OK` | `401 Unauthorized` |
| `GET /api/admin/users` | — | `403 Forbidden` | `200 OK` | `401 Unauthorized` |
| `GET /api/admin/overview` | — | `403 Forbidden` | `200 OK` | `401 Unauthorized` |
| `GET /api/unmapped/route` | — | — | — | `401 Unauthorized` (fail-closed) |

---

## Project Structure

```text
Assignment-7-Spring-Security-JWT/
├── pom.xml
├── README.md
├── docs/
│   ├── SECURITY_FLOW.md
│   ├── JWT_SECURITY_CONCEPTS.md
│   ├── SECURITY_REVIEW_CHECKLIST.md
│   └── endpoint-test-evidence.txt
└── src/
    ├── main/
    │   ├── java/com/hcl/assignment7/security/
    │   │   ├── SecurityJwtApplication.java
    │   │   ├── config/
    │   │   │   ├── JwtProperties.java
    │   │   │   ├── SecurityConfig.java
    │   │   │   └── TimeConfig.java
    │   │   ├── controller/
    │   │   │   ├── AuthController.java
    │   │   │   └── CampusPortalController.java
    │   │   ├── dto/
    │   │   │   ├── ApiErrorResponse.java
    │   │   │   ├── LoginRequest.java
    │   │   │   └── LoginResponse.java
    │   │   ├── exception/
    │   │   │   └── GlobalExceptionHandler.java
    │   │   └── jwt/
    │   │       ├── JwtAuthenticationFilter.java
    │   │       ├── JwtClaims.java
    │   │       ├── JwtService.java
    │   │       └── JwtValidationException.java
    │   └── resources/application.yml
    └── test/java/com/hcl/assignment7/security/
        ├── SecurityIntegrationTest.java
        └── jwt/JwtServiceTest.java
```

---

## How to Run & Verify

```powershell
# Run all unit + MockMvc integration tests
mvn test

# Start the application on http://localhost:8082
mvn spring-boot:run
```

### Sample `curl` Verification

```powershell
# 1. Public health check
curl http://localhost:8082/api/public/health

# 2. Login as test student
$token = (Invoke-RestMethod -Method Post -Uri http://localhost:8082/api/auth/login `
  -ContentType "application/json" `
  -Body '{"username":"student.test","password":"StudentTest#2026"}').accessToken

# 3. Call student dashboard (200 OK)
Invoke-RestMethod -Uri http://localhost:8082/api/students/dashboard `
  -Headers @{ Authorization = "Bearer $token" }

# 4. Call admin endpoint with student token (403 Forbidden)
Invoke-WebRequest -Uri http://localhost:8082/api/admin/users `
  -Headers @{ Authorization = "Bearer $token" }
```
