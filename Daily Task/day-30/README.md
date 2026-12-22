# Day 30: Validation & Error Handling (`@Valid`, Custom Validators, `@RestControllerAdvice`, RFC 7807 `ProblemDetail`)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 6 (Validation & Error Handling — NFR-13 Compliance)  
**Deliverables:** `books-api/`, `campus-item-api/`, `ERROR_RESPONSE_SAMPLES.md`, `README.md`  
**Location:** `Daily Task/day-30/`

---

## 1. Deliverables Summary

1. **[`books-api/`](books-api/)** — Bean Validation + custom `@ValidIsbn` ISBN-10/ISBN-13 checksum validator + `@RestControllerAdvice` returning RFC 7807 `ProblemDetail` with `errors[]`.
2. **[`campus-item-api/`](campus-item-api/)** — Bean Validation across all Campus Lost & Found request DTOs + two custom business-rule annotations:
   - **`@ValidCustodyLocker`:** Enforces `^(LOCKER|BIN)-[A-Z0-9]{2,8}$` for FR2 custody lockers.
   - **`@ValidCampusEmail`:** Enforces official `@campus.edu` / `.campus.edu` institutional addresses.
   - **`GlobalProblemDetailAdvice`:** Uniform RFC 7807 `ProblemDetail` (`type`, `title`, `status`, `detail`, `errors[]`) with zero stack-trace exposure (**NFR-13**).
3. **[`ERROR_RESPONSE_SAMPLES.md`](ERROR_RESPONSE_SAMPLES.md):** Sample `400` and `404` `application/problem+json` payloads.

---

## 2. How to Run & Verify

```bash
cd books-api && mvn test
cd ../campus-item-api && mvn test
```
