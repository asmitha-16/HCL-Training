# Day 35 — Pair Code Review & PR Resolution (`item-service`, Service 1)

**Service Reviewed:** [`Project/services/item-service/`](../../Project/services/item-service/) (`M2 Reports Intake` + `M3 Matching Engine`)  
**Review Baseline:** Concept Mandate Rows 5–6 (REST Design, Validation & `ProblemDetail`, OpenAPI/Swagger, Spring Data JPA + Flyway + Relationships + Pagination + `@Transactional`)  
**Status:** All review comments resolved and verified via `ItemServiceApplicationTest` (`mvn test`).

---

## 1. Review Comments & Resolutions (PR Checklist)

| # | Severity | Layer | Review Finding | Resolution Applied |
| :-: | :---: | :--- | :--- | :--- |
| **PR-1** | High | Controller / Validation | `PATCH /api/v1/lost-reports/{id}` was missing `@Valid`, and `PatchLostReportRequest` / `PatchFoundItemRequest` had no Bean Validation constraints. | Added `@Valid` on `patchLost` and `patchFound`; added `@Size` and `@Pattern` constraints for valid status enums and custody locker format in `ItemServiceDtos.java`. |
| **PR-2** | High | Controller / API Completeness | `PatchFoundItemRequest` existed in `ItemServiceDtos` but `PATCH /api/v1/found-items/{id}` and `DELETE /api/v1/lost-reports/{id}` were not exposed; reference endpoints `/categories` and `/locations` were missing. | Added `PATCH /api/v1/found-items/{id}` (with `HANDED_OVER` revert guard returning `409 Conflict`), `DELETE /api/v1/lost-reports/{id}` (`204 No Content`), `GET /api/v1/categories`, and `GET /api/v1/locations`. |
| **PR-3** | High | Exception Handling (NFR-13) | `GlobalItemExceptionHandler` only handled `MethodArgumentNotValidException` and `NoSuchElementException`. Malformed JSON, type mismatches, optimistic lock/constraint conflicts, and unexpected errors were unmapped. | Added handlers for `HttpMessageNotReadableException` (`400`), `MethodArgumentTypeMismatchException` (`400`), `IllegalArgumentException` (`400`), `IllegalStateException`/`ObjectOptimisticLockingFailureException`/`DataIntegrityViolationException` (`409`), and a safe generic `Exception` fallback (`500`, zero stack trace leak). Added `timestamp`, `instance`, and `rejectedValue`. |
| **PR-4** | Medium | OpenAPI / Swagger (NFR-14) | Controller methods had `@Operation` summaries only—missing `@ApiResponses`, `ProblemDetail` error schemas, `@Parameter` docs, and `@Schema` descriptions on DTO fields. | Documented every endpoint with `@ApiResponses` (`200`/`201`/`204`/`400`/`404`/`409`), `application/problem+json` schema refs, `@Parameter` examples, and `@Schema` descriptions on all request/response DTOs. Exported verified spec to [`item-service-openapi.json`](item-service-openapi.json). |
| **PR-5** | Low | Repository Hygiene | `CategoryRepository.java` contained 8 unused imports (`Page`, `Pageable`, `Query`, `Param`, `LocalDate`, `List`, wildcard `entity.*`). | Removed all unused imports and switched to explicit `CategoryEntity` import. |
| **PR-6** | Medium | Test Coverage | `ItemServiceApplicationTest` did not verify `PATCH`, `DELETE`, `size=500` pagination capping, malformed JSON handling, invalid `PATCH` status, expiry batches, or reference endpoints. | Expanded `ItemServiceApplicationTest` to assert full CRUD lifecycle, NFR-04 `size` cap (`500 -> 100`), NFR-P1 JSON/XML masking, FR3 `< 1000 ms` matching, FR7 expiry batch, NFR-13 `400`/`404` `ProblemDetail`, `/actuator/health`, and live `/v3/api-docs` export. |

---

## 2. Concept Mandate Rows 5–6 Compliance Matrix

| Criterion | Evidence in `Project/services/item-service/` | Status |
| :--- | :--- | :---: |
| Layered architecture & constructor DI | `ItemController`, `ItemDomainService`, `*Repository`, `*Entity` (zero field injection) | PASS |
| Resource-oriented REST + DTOs + Content Negotiation | `/api/v1/*`, Java `record` DTOs, JSON & XML (`Accept` header), `201 + Location`, `204` | PASS |
| Bean Validation + Custom Validator | `@Valid` on all `POST`/`PATCH`, `@Size`, `@PositiveOrZero`, `@PastOrPresent`, `@ValidCustodyLocker` | PASS |
| Global `@RestControllerAdvice` + RFC 7807 `ProblemDetail` | `GlobalItemExceptionHandler` (`400`/`404`/`409`/`500`, `errors[]`, `timestamp`, `instance`, no stack traces) | PASS |
| OpenAPI 3 / Swagger UI + Exported Spec | `springdoc-openapi-starter-webmvc-ui` `2.8.17`, JWT `@SecurityScheme`, `@ApiResponses`, [`item-service-openapi.json`](item-service-openapi.json) | PASS |
| Spring Data JPA + Flyway + MySQL Profile | `ddl-auto: validate`, `open-in-view: false`, `V1` & `V2` SQL migrations, `application-mysql.yml` (`${DB_PASSWORD}`) | PASS |
| Relationships, N+1 Fix, Pagination & `@Transactional` | `@ManyToOne` category/location, `JOIN FETCH` queries with `countQuery`, `Pageable` capped at `100`, `@Transactional(rollbackFor = Exception.class)`, `@Version` | PASS |
| Automated Verification | `mvn test` passes cleanly on H2 MySQL-mode with Flyway enabled | PASS |
