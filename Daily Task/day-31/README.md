# Day 31: API Documentation (OpenAPI 3.0 & Swagger UI)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 6 (API Documentation — NFR-14 Compliance)  
**Deliverables:** `books-api/`, `campus-item-api/`, `books-openapi.json`, `campus-openapi.json`, `README.md`  
**Location:** `Daily Task/day-31/`

---

## 1. Deliverables Summary

1. **[`books-api/`](books-api/)** — School Library Books API documented with `springdoc-openapi-starter-webmvc-ui` (`2.8.17`):
   - `@OpenAPIDefinition`, `@Tag`, `@Operation`, `@ApiResponses`, and `@Schema` examples.
   - Swagger UI at `http://localhost:8080/swagger-ui/index.html`, OpenAPI JSON at `/v3/api-docs`, exported to [`books-openapi.json`](books-openapi.json).
2. **[`campus-item-api/`](campus-item-api/)** — Campus Lost & Found Portal API documented end-to-end:
   - Covers M1 JWT `@SecurityScheme(type = HTTP, scheme = "bearer", bearerFormat = "JWT")`, M2 Intake (FR1/FR2), M3 Matching (FR3/NFR-P2), M4 Claims & Handover (FR4/FR5/FR6), and M5 Expiry & Analytics (FR7/FR8).
   - Every endpoint defines response codes (`200`/`201`/`204`/`400`/`403`/`404`/`409`) with RFC 7807 `ProblemDetail` schema references.
   - Exported and verified in [`campus-openapi.json`](campus-openapi.json) (also synchronized with `Project/openapi.json`).

---

## 2. How to Run & Verify

```bash
cd books-api && mvn test
cd ../campus-item-api && mvn test
```
