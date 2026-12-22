# Day 33: Spring Data JPA — Part 2 (Relationships, Pagination, N+1 Fix, `@Transactional`, `@Version`)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 6 (Spring Data JPA — Part 2 & NFR-04 / NFR-05 Compliance)  
**Deliverables:** `books-api/`, `campus-portal-jpa/`, `README.md`  
**Location:** `Daily Task/day-33/`

---

## 1. Deliverables Summary

1. **[`books-api/`](books-api/)** — `AuthorJpaEntity` (`@OneToMany`) $\leftrightarrow$ `BookJpaEntity` (`@ManyToOne(fetch = LAZY)`, `@Version`):
   - Eliminated N+1 queries using `LEFT JOIN FETCH a.books` (verified via Hibernate `Statistics`: `1` SQL statement).
   - Paginated & sorted listing (`Page<BookJpaEntity>`, `Pageable`, `Sort`).
   - Transactional `borrowBook` rollback proof & `ObjectOptimisticLockingFailureException` conflict demo.
2. **[`campus-portal-jpa/`](campus-portal-jpa/)** — Campus Lost & Found concurrency-sensitive JPA layer:
   - Entity graph: `CategoryEntity`, `LocationEntity`, `FoundItemEntity` (`@Version`), `ClaimEntity` (`@Version`), `HandoverEntity` (`@OneToOne` unique `claim_id` & `found_id`).
   - **NFR-04 Pagination & N+1 Prevention:** `findAllWithDetails(Pageable)` uses `JOIN FETCH` + caps page size (`default = 20`, `max = 100`).
   - **FR6 + NFR-05 Concurrency Guard:** `ClaimHandoverTransactionService.approveClaimSafely` acquires a pessimistic row lock (`LockModeType.PESSIMISTIC_WRITE`) + `@Version`, guaranteeing `1` winner and rejecting competing concurrent threads.
   - **FR5 Atomic Handover Rollback:** `recordHandover(..., simulateFailure = true)` rolls back all 3 table writes cleanly.

---

## 2. How to Run & Verify

```bash
cd books-api && mvn test
cd ../campus-portal-jpa && mvn test
```
