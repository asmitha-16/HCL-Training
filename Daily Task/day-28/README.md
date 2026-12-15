# Day 28: RESTful API Development — Part 1 (Controllers, DTO Records, Mappers, Postman Collections)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 6 (Spring WebMVC REST Controllers & DTO Mapping)  
**Deliverables:** `books-api/`, `campus-item-api/`, `postman/` collections, `README.md`  
**Location:** `Daily Task/day-28/`

---

## 1. Deliverables Summary

1. **[`books-api/`](books-api/)** — School Library Books REST API (`@RestController`, `@RequestMapping("/api/v1/books")`):
   - Separates internal `BookEntity` from immutable Java `record` DTOs (`CreateBookRequest`, `UpdateBookRequest`, `PatchBookRequest`, `BookResponse`) via `BookMapper`.
   - Supports query-param search (`?title=&author=&category=&available=`), `POST` returning **`201 Created`** + `Location` header, `PUT`/`PATCH` (`200 OK`), and `DELETE` returning **`204 No Content`**.
2. **[`campus-item-api/`](campus-item-api/)** — Campus Lost & Found Portal Domain Module (`M2 Reports Intake Service`) REST API:
   - **[`LostReportController`](campus-item-api/src/main/java/com/campus/lostandfound/api/controller/LostReportController.java)** (`/api/v1/lost-reports`): Full CRUD + `?category=&status=&location=&keyword=` search + `PATCH` status transitions + `201 Created` (`Location` header) + `204 No Content`.
   - **[`FoundItemController`](campus-item-api/src/main/java/com/campus/lostandfound/api/controller/FoundItemController.java)** (`/api/v1/found-items`): Full CRUD + automatic 60-day `expiryDate` calculation (FR7) + **NFR-P1** photo masking (`maskedPhotoUrl` by default; `X-Campus-Role: SECURITY_DESK` reveals `originalPhotoUrl`) + `409 Conflict` guard against deleting items with active claims.
   - **[`ItemDtos`](campus-item-api/src/main/java/com/campus/lostandfound/api/dto/ItemDtos.java)** & **[`ItemDtoMapper`](campus-item-api/src/main/java/com/campus/lostandfound/api/mapper/ItemDtoMapper.java)**: Immutable Java `record` request/response contracts hiding internal `secretVerificationHint` from public API payloads.
   - **[`RestExceptionHandler`](campus-item-api/src/main/java/com/campus/lostandfound/api/controller/RestExceptionHandler.java)**: `@RestControllerAdvice` returning RFC 7807 `ProblemDetail` (`400`, `404`, `409`, `422`).
3. **Postman v2.1 Collections ([`postman/`](postman/)):**
   - [`Books_API.postman_collection.json`](postman/Books_API.postman_collection.json)
   - [`Campus_Lost_Found_Item_API.postman_collection.json`](postman/Campus_Lost_Found_Item_API.postman_collection.json)

---

## 2. How to Run & Test

```bash
# Test & run Books API
cd books-api
mvn test
mvn spring-boot:run

# Test & run Campus Lost & Found Item API
cd ../campus-item-api
mvn test
mvn spring-boot:run
```
