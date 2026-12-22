# Day 35: Project Build Day — Service 1 (`item-service` Consolidation)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 6 Consolidation — Service 1 (`M2 Reports Intake` + `M3 Matching Engine`)  
**Deliverables:** Consolidated [`../../Project/services/item-service/`](../../Project/services/item-service/), [`CODE_REVIEW_PR.md`](CODE_REVIEW_PR.md), [`item-service-openapi.json`](item-service-openapi.json), `README.md`  
**Location:** `Daily Task/day-35/`

---

## 1. Service 1 Scope & Architecture

`item-service` is the productionized first domain microservice of the **Campus Lost and Found Portal (JFS-40)**, running on port **`8081`**:

- **Layered Spring Boot 3.5.16 architecture:** `controller` → `service` → `repository` → `entity`, with immutable Java `record` DTOs, custom `@ValidCustodyLocker` validation, and RFC 7807 `ProblemDetail` global exception handling (`GlobalItemExceptionHandler`).
- **Persistence & Migrations:** Spring Data JPA (`ddl-auto: validate`, `open-in-view: false`) + Flyway migrations (`V1__init_item_service.sql`, `V2__seed_item_service.sql`), `JOIN FETCH` queries eliminating N+1 selects, and optimistic locking (`@Version`).
- **Content Negotiation:** Supports `application/json` and `application/xml` on core lost/found/match endpoints via `jackson-dataformat-xml`.
- **Observability & Docs:** Spring Boot Actuator (`/actuator/health`, `/actuator/info`) and `springdoc-openapi-starter-webmvc-ui` (`/swagger-ui/index.html`, `/v3/api-docs`), exported to [`item-service-openapi.json`](item-service-openapi.json).

---

## 2. Complete Endpoint Matrix (`/api/v1`)

| Method | Path | Purpose | Success | Error Codes |
| :--- | :--- | :--- | :---: | :---: |
| `GET` | `/api/v1/categories` | List campus item categories | `200` | — |
| `GET` | `/api/v1/locations` | List campus locations & custody desks | `200` | — |
| `GET` | `/api/v1/lost-reports` | Paginated lost reports (`default=20, max=100`, NFR-04) | `200` | — |
| `GET` | `/api/v1/lost-reports/{id}` | Get lost report by ID (FR1) | `200` | `404` |
| `POST` | `/api/v1/lost-reports` | Create lost report (`@Valid`, `Location` header) | `201` | `400`, `404` |
| `PATCH` | `/api/v1/lost-reports/{id}` | Partial update with validated fields & status enum | `200` | `400`, `404` |
| `DELETE` | `/api/v1/lost-reports/{id}` | Delete lost report | `204` | `404` |
| `GET` | `/api/v1/lost-reports/{id}/matches` | Ranked match suggestions `< 1 s` (FR3, NFR-P2) | `200` | `404` |
| `GET` | `/api/v1/found-items` | Paginated found items with NFR-P1 photo masking | `200` | — |
| `GET` | `/api/v1/found-items/{id}` | Get found item with NFR-P1 role masking | `200` | `404` |
| `POST` | `/api/v1/found-items` | Log found item (`@ValidCustodyLocker`, 60-day expiry) | `201` | `400`, `404` |
| `PATCH` | `/api/v1/found-items/{id}` | Partial update locker/description/status (guards `HANDED_OVER`) | `200` | `400`, `404`, `409` |
| `POST` | `/api/v1/expiry-batches` | Flag 60-day unclaimed items for donation (FR7) | `200` | — |

---

## 3. How to Run & Verify

```powershell
# Run full integration test suite (exports OpenAPI spec to target/item-service-openapi.json)
cd Project/services/item-service
mvn test

# Start Service 1 locally on http://localhost:8081
mvn spring-boot:run
```

- **Swagger UI:** `http://localhost:8081/swagger-ui/index.html`
- **OpenAPI JSON:** `http://localhost:8081/v3/api-docs` (exported snapshot: [`item-service-openapi.json`](item-service-openapi.json))
- **Health Check:** `http://localhost:8081/actuator/health`
