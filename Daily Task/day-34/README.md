# Day 34: AI Integration (Spring Boot) — `claim-service` Review & Remediation

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 6 (AI Integration — Spring Boot)  
**Deliverables:** `claim-service/` (M4 Claims & Handover + M5 Analytics + Feign Contract), `AI_REVIEW_LOG.md`, `Project/AI-USAGE.md`, `README.md`  
**Location:** `Daily Task/day-34/`

---

## 1. Deliverables Summary

1. **[`AI_REVIEW_LOG.md`](AI_REVIEW_LOG.md)** — Documents **7 genuine Spring Boot AI violations** caught and fixed from Copilot's raw draft (entity exposure, field injection, action-verb URLs, missing `@Valid`, missing `201 + Location`, missing NFR-04 pagination, missing `@Transactional` / FR6 guard / unchecked `Optional.get()`).
2. **[`claim-service/`](claim-service/)** — Refactored Spring Boot 3.5.16 microservice implementing:
   - **M4 Claims & Handover (FR4, FR5, FR6):** `POST /api/v1/found-items/{foundId}/claims`, `GET /api/v1/claims` (paginated), `PATCH /api/v1/claims/{claimId}` (FR6 anti-duplicate guard), `POST /api/v1/handovers`.
   - **M5 Recovery Analytics (FR8):** `GET /api/v1/analytics/recovery-rate`.
   - **Feign Contract:** `ItemServiceClient` (`Optional<ItemSummary>`, status sync).
   - **NFR-13 Compliance:** `GlobalClaimExceptionHandler` returning RFC 7807 `ProblemDetail`.
3. **[`../../Project/AI-USAGE.md`](../../Project/AI-USAGE.md)** — Updated with Section 4 logging Day 34 Spring Boot AI corrections.

---

## 2. How to Run & Verify

```bash
cd claim-service && mvn test
```
