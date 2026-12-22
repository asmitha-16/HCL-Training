# Day 32: Spring Data JPA — Part 1 (Entities, Repositories, `@Query`, Flyway Migrations)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 6 (Spring Data JPA — Part 1)  
**Deliverables:** `books-api/`, `item-service/`, Flyway SQL migrations, `README.md`  
**Location:** `Daily Task/day-32/`

---

## 1. Deliverables Summary

1. **[`books-api/`](books-api/)** — School Library Books API backed by Spring Data JPA + Flyway:
   - `BookJpaEntity` (`@Entity`, `@Table(name = "books")`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`).
   - `BookRepository` with derived query `findByAuthorContainingIgnoreCase` and JPQL `@Query searchAvailableByTitle`.
   - Flyway migrations `V1__create_books_table.sql` & `V2__seed_books.sql` with `ddl-auto: validate`.
2. **[`item-service/`](item-service/)** — Campus Lost & Found `M2 Reports Intake Service` migrated from in-memory storage to JPA + Flyway:
   - Entities: `CategoryJpaEntity`, `LocationJpaEntity`, `LostReportJpaEntity`, `FoundItemJpaEntity`.
   - Repositories: `CategoryRepository`, `LocationRepository`, `LostReportRepository`, `FoundItemRepository` (including FR7 `findExpiringUnclaimedItems`).
   - Flyway migrations `V1__init_item_service_schema.sql` & `V2__seed_item_service_data.sql` aligned with `Project/database/schema.sql`.
   - Profiles: default H2 MySQL-mode (`MODE=MySQL`) for zero-setup verification + `application-mysql.yml` for MySQL 8.0 (`${DB_PASSWORD}` env var per NFR-02).
   - **Restart Persistence Proof:** `ItemServiceJpaTest.dataPersistsAcrossApplicationRestarts` starts two consecutive Spring Boot contexts against a persistent file DB and verifies `LOST-999` survives restarts.

---

## 2. How to Run & Verify

```bash
cd books-api && mvn test
cd ../item-service && mvn test
```
