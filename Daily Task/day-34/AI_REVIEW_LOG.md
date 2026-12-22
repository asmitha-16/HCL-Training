# Day 34 — AI Integration (Spring Boot): Copilot Code Review & Remediation Log

**Project:** Campus Lost & Found Portal (JFS-40) — `claim-service` (`M4 Claims & Handover` + `M5 Recovery Analytics`)  
**Rubric Target:** Generate Spring Boot CRUD / Domain module with AI, audit against REST + Validation + JPA checklist, and fix **$\ge$ 5 genuine issues**.

---

## 1. Raw Copilot Draft (Before Review — Containing 7 Intentional Violations)

Prompt given to Copilot:
> *"Generate a Spring Boot controller, repository, and service for managing Campus Lost & Found claims and handovers with approval and stats endpoints."*

```java
@RestController
@RequestMapping("/api/claim") // Issue 1: Singular noun & unversioned path
public class AiDraftClaimController {

    @Autowired // Issue 2: Field injection instead of constructor injection
    private ClaimRepository claimRepo;

    @GetMapping("/all") // Issue 3: Exposes JPA Entity directly & has NO pagination (violates NFR-04)
    public List<ClaimEntity> getAllClaims() {
        return claimRepo.findAll(); // Leaks internal quizAnswerSecret + version fields!
    }

    @PostMapping("/submitClaim") // Issue 4: Action verb in URL, returns 200 OK instead of 201 + Location, missing @Valid
    public ClaimEntity submit(@RequestBody ClaimEntity claim) {
        return claimRepo.save(claim); // Issue 5: Allows raw entity binding (mass assignment of status="APPROVED")
    }

    @PostMapping("/approveClaim/{id}") // Issue 6: Verb in URL, missing @Transactional, NO FR6 duplicate-approval check!
    public String approve(@PathVariable String id) {
        ClaimEntity c = claimRepo.findById(id).get(); // Issue 7: Unchecked Optional.get() -> 500 Internal Server Error
        c.setStatus("APPROVED");
        claimRepo.save(c);
        return "Approved";
    }
}
```

---

## 2. Issues Found and Fixed (7 Genuine Spring Boot Violations Fixed)

| # | AI Violation Category | Defect Found in Raw Copilot Output | Production Fix Applied in `day-34/claim-service/` |
| :-: | :--- | :--- | :--- |
| **1** | **REST Naming & Versioning** | Used singular unversioned `/api/claim` and action-verb URLs (`/submitClaim`, `/approveClaim/{id}`). | Standardized to plural, versioned resource paths: `/api/v1/found-items/{foundId}/claims`, `/api/v1/claims`, `PATCH /api/v1/claims/{claimId}`, `/api/v1/handovers`, `/api/v1/analytics/recovery-rate`. |
| **2** | **Dependency Injection** | Used `@Autowired` field injection on `claimRepo`, making unit testing brittle and hiding dependencies. | Enforced constructor injection across `ClaimHandoverController` and `ClaimHandoverService`. |
| **3** | **Entity Exposure & PII Leak** | Returned `List<ClaimEntity>` directly from controller, exposing internal `quizAnswerSecret` and JPA `@Version` fields. | Introduced immutable Java `record` DTOs (`SubmitClaimRequest`, `ReviewClaimRequest`, `ClaimResponse`, `HandoverResponse`, `RecoveryMetricsResponse`). |
| **4** | **Missing `@Valid` & Mass Assignment** | Bound raw `ClaimEntity` in `@RequestBody` with no Bean Validation, allowing callers to inject `status: "APPROVED"` on submission. | Added `@Valid` on every `@RequestBody` with `@NotBlank`, `@Size`, `@Pattern(regexp = "APPROVED|REJECTED")` and server-controlled initial status `PENDING_VERIFICATION`. |
| **5** | **Wrong HTTP Status Codes & Missing `Location`** | `POST` returned `200 OK` with raw string `"Approved"` instead of `201 Created` + `Location` URI or `ProblemDetail`. | `POST /found-items/{foundId}/claims` and `POST /handovers` return `201 Created` + `Location` header; errors return uniform RFC 7807 `ProblemDetail` via `GlobalClaimExceptionHandler` (NFR-13). |
| **6** | **Missing Pagination (NFR-04)** | `findAll()` returned unbounded list, risking OOM and >500ms latency on 10k rows. | Replaced with `Page<ClaimResponse>` enforcing `DEFAULT_PAGE_SIZE = 20` and `MAX_PAGE_SIZE = 100` sorted by `submittedAt DESC`. |
| **7** | **Missing `@Transactional`, FR6 Guard & Unchecked `.get()`** | `Optional.get()` threw `NoSuchElementException` (500); lacked `@Transactional` and FR6 duplicate-approval check. | Wrapped `reviewClaim` and `recordHandover` in `@Transactional(rollbackFor = Exception.class)` + `synchronized` + `existsByFoundIdAndStatusIn(...)` throwing `IllegalStateException` (`409 Conflict`), and `orElseThrow(NoSuchElementException::new)` mapped cleanly to `404 ProblemDetail`. |

---

## 3. Verification Summary
All 7 fixes are compiled and verified in [`claim-service/`](claim-service/) via [`ClaimServiceIntegrationTest.java`](claim-service/src/test/java/com/campus/lostandfound/claim/ClaimServiceIntegrationTest.java) covering:
- `400 ProblemDetail` on invalid `@Valid` input
- `201 Created` + `Location` header on claim submission
- **FR6** automatic rejection of competing claims & `409 Conflict` on duplicate approval
- **FR5** transactional handover + Feign `ItemServiceClient` status synchronization
- **NFR-04** paginated claims & **FR8** recovery rate analytics (`GET /api/v1/analytics/recovery-rate`)
