# Day 29: RESTful API Development — Part 2 (Content Negotiation, PATCH, Nested Resources, Versioning)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 6 (RESTful API Development — Part 2)  
**Deliverables:** `books-api/`, `campus-item-api/`, `postman/`, `README.md`  
**Location:** `Daily Task/day-29/`

---

## 1. Deliverables Summary

1. **[`books-api/`](books-api/)** — Extended School Library Books REST API (`jackson-dataformat-xml`):
   - **Content Negotiation:** Every endpoint supports `Accept: application/json` and `Accept: application/xml` (`produces`/`consumes`).
   - **Partial Updates (`PATCH`):** `PATCH /api/v1/books/{id}` updates only non-null fields (`title`, `category`, `totalCopies`, `availableCopies`) with invariant guards.
   - **Nested Resources:** `GET /api/v1/authors`, `GET /api/v1/authors/{authorId}/books`, `POST /api/v1/authors/{authorId}/books`.
2. **[`campus-item-api/`](campus-item-api/)** — Complete `M2 Reports Intake + M3 Matching` endpoints:
   - **Content Negotiation:** JSON and XML responses across `LostReportController`, `FoundItemController`, and `CategoryLocationController`.
   - **Partial `PATCH` Updates:** `PATCH /api/v1/lost-reports/{id}` and `PATCH /api/v1/found-items/{id}` (partial locker reassignment, status transition, description update without overwriting existing fields).
   - **Nested Domain Resources:**
     - `GET /api/v1/lost-reports/{id}/matches` (FR3 + NFR-P2)
     - `POST /api/v1/found-items/{id}/claims` (FR4)
     - `GET /api/v1/categories/{code}/found-items`
     - `GET /api/v1/locations/{code}/lost-reports`
   - **API Versioning Strategy:** Primary URI versioning (`/api/v1/...`) paired with `X-API-Version: 1` response header (tradeoffs vs Header/Media-Type versioning documented).
3. **[`postman/`](postman/):** Updated Postman v2.1 collections for both APIs.

---

## 2. How to Run & Verify

```bash
cd books-api && mvn test
cd ../campus-item-api && mvn test
```
