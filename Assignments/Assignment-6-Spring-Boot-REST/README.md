# Assignment 6 — Spring Core, Spring Boot, and REST

- **Assignment Number:** Assignment 6
- **Student Details:** Asmitha B (`asmitha-16`)
- **Repository:** [`https://github.com/asmitha-16/HCL-Training`](https://github.com/asmitha-16/HCL-Training)

## Problem Statement

1. Develop a Spring Boot REST service for managing student records.
2. Separate controller, service, repository, entity, and DTO responsibilities.
3. Implement `GET`, `POST`, `PUT`, `PATCH`, and `DELETE` operations where appropriate.
4. Validate incoming data using Bean Validation and `@Valid`.
5. Implement centralized error handling using `@ControllerAdvice`.
6. Document the API endpoints and request/response formats using OpenAPI.

---

## Architecture Explanation

The application follows a clean **layered Spring Boot architecture** with strict separation of concerns and constructor-based dependency injection (Spring Core IoC):

```text
HTTP Request
     │
     ▼
StudentController (@RestController, @Validated, @Valid)
     │  Accepts/returns DTOs; maps HTTP verbs, status codes, and OpenAPI docs
     ▼
StudentService / StudentServiceImpl (@Service, @Transactional)
     │  Enforces uniqueness & business rules; coordinates DTO mapping via StudentMapper
     ▼
StudentRepository (JpaRepository<Student, Long>)
     │  Data access & custom JPQL search query against H2 relational database
     ▼
Student (@Entity, @Table("students"))
```

- **Controller (`controller/StudentController.java`):** Exposes `/api/v1/students` REST endpoints, validates path/query parameters via `@Validated` and request bodies via `@Valid`, returns appropriate HTTP statuses (`200`, `201` with `Location` header, `204`), and provides OpenAPI annotations (`@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`).
- **Service (`service/StudentService.java`, `service/StudentServiceImpl.java`):** Isolates business logic from web and persistence layers—normalizes inputs, checks duplicate `studentCode`/`email` conflicts, validates non-empty `PATCH` payloads, and manages transaction boundaries (`@Transactional`).
- **Repository (`repository/StudentRepository.java`):** Extends `JpaRepository<Student, Long>` with derived existence/lookup queries and a parameterized JPQL `searchStudents` query for multi-criteria filtering.
- **Entity (`entity/Student.java`, `entity/StudentStatus.java`):** JPA entity mapped to the `students` table with lifecycle timestamps (`@PrePersist`, `@PreUpdate`) and status enum (`ACTIVE`, `PROBATION`, `GRADUATED`, `INACTIVE`). Entities are never exposed directly over HTTP.
- **DTO & Mapper (`dto/`):** Separate immutable Java `record` types for each operation:
  - `CreateStudentRequest` (`POST`)
  - `UpdateStudentRequest` (`PUT`)
  - `PatchStudentRequest` (`PATCH`)
  - `StudentResponse` (API output including computed letter `grade`)
  - `StudentMapper` (`@Component` translating between entities and DTOs)
- **Centralized Error Handling (`exception/GlobalExceptionHandler.java`):** Annotated with `@ControllerAdvice`, converts validation failures (`MethodArgumentNotValidException`, `ConstraintViolationException`), malformed JSON (`HttpMessageNotReadableException`), invalid path/query types (`MethodArgumentTypeMismatchException`), empty `PATCH` payloads (`InvalidPatchRequestException`), missing records (`ResourceNotFoundException` -> `404`), and uniqueness conflicts (`DuplicateResourceException` -> `409`) into a uniform `ApiErrorResponse` JSON payload.
- **Configuration & OpenAPI (`config/OpenApiConfig.java`, `config/StudentDataInitializer.java`):** Configures OpenAPI 3 metadata for Swagger UI and seeds 5 initial student records at startup (`STU-001` through `STU-005`).

---

## API Endpoints Summary

Base URL: `http://localhost:8080/api/v1/students`

| Method | Path | Purpose | Success Status |
|---|---|---|---|
| `GET` | `/api/v1/students` | List/filter students (`department`, `status`, `minMarks`, `keyword`) | `200 OK` |
| `GET` | `/api/v1/students/{id}` | Retrieve student by numeric ID (`>= 1`) | `200 OK` |
| `GET` | `/api/v1/students/code/{studentCode}` | Retrieve student by unique student code | `200 OK` |
| `POST` | `/api/v1/students` | Create a new student record | `201 Created` (`Location` header) |
| `PUT` | `/api/v1/students/{id}` | Full replacement of an existing student record | `200 OK` |
| `PATCH` | `/api/v1/students/{id}` | Partial update of provided non-null fields | `200 OK` |
| `DELETE` | `/api/v1/students/{id}` | Delete a student record | `204 No Content` |

### Sample Request (`POST /api/v1/students`)

```json
{
  "studentCode": "STU-101",
  "fullName": "Priya Sundaram",
  "email": "priya.sundaram@hcl.edu",
  "department": "Computer Science",
  "enrollmentYear": 2025,
  "marks": 91
}
```

### Sample Error Response (`400 Bad Request` via `@ControllerAdvice`)

```json
{
  "timestamp": "2026-12-17T07:50:46.169779200Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more request fields",
  "path": "/api/v1/students",
  "fieldErrors": {
    "fullName": "Full name must be between 2 and 80 characters",
    "marks": "Marks must not exceed 100",
    "studentCode": "Student code must match format like STU-001 (2-5 uppercase letters, hyphen, 3-6 digits)"
  }
}
```

---

## Folder Structure

```text
Assignment-6-Spring-Boot-REST/
├── pom.xml
├── README.md
├── docs/
│   ├── openapi.json
│   ├── swagger-ui.png
│   └── endpoint-test-evidence.txt
└── src/
    ├── main/
    │   ├── java/com/hcl/assignment6/student/
    │   │   ├── StudentManagementApplication.java
    │   │   ├── config/
    │   │   │   ├── OpenApiConfig.java
    │   │   │   └── StudentDataInitializer.java
    │   │   ├── controller/
    │   │   │   └── StudentController.java
    │   │   ├── dto/
    │   │   │   ├── CreateStudentRequest.java
    │   │   │   ├── PatchStudentRequest.java
    │   │   │   ├── StudentMapper.java
    │   │   │   ├── StudentResponse.java
    │   │   │   └── UpdateStudentRequest.java
    │   │   ├── entity/
    │   │   │   ├── Student.java
    │   │   │   └── StudentStatus.java
    │   │   ├── exception/
    │   │   │   ├── ApiErrorResponse.java
    │   │   │   ├── DuplicateResourceException.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   ├── InvalidPatchRequestException.java
    │   │   │   └── ResourceNotFoundException.java
    │   │   ├── repository/
    │   │   │   └── StudentRepository.java
    │   │   └── service/
    │   │       ├── StudentService.java
    │   │       └── StudentServiceImpl.java
    │   └── resources/
    │       └── application.yml
    └── test/
        └── java/com/hcl/assignment6/student/
            ├── controller/
            │   └── StudentControllerIntegrationTest.java
            └── service/
                └── StudentServiceImplTest.java
```

---

## Build, Test & Run Commands

```bash
# Run unit & integration tests
mvn clean test

# Package executable JAR
mvn clean package

# Start the Spring Boot service
java -jar target/student-management-api-1.0.0.jar
```

Once running:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **H2 Console:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:student_db`, user: `sa`, empty password)

---

## OpenAPI Documentation & Endpoint Test Evidence

- **Automated Tests (`mvn clean test`):** `13` tests run, `0` failures, `0` errors, `0` skipped (`StudentControllerIntegrationTest` + `StudentServiceImplTest`).
- **Live HTTP Endpoint Evidence:** All 12 live HTTP checks (`GET`, filtered `GET`, `GET/{id}`, `GET/code/{studentCode}`, `POST` `201`, `PUT` `200`, `PATCH` `200`, `POST` validation `400`, `POST` duplicate `409`, empty `PATCH` `400`, `DELETE` `204`, `GET` deleted `404`) are recorded in [`docs/endpoint-test-evidence.txt`](docs/endpoint-test-evidence.txt).
- **Exported OpenAPI 3 Specification:** [`docs/openapi.json`](docs/openapi.json).

![Swagger UI OpenAPI Documentation](docs/swagger-ui.png)
