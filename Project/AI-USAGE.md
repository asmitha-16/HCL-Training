# AI-USAGE.md — Artificial Intelligence Augmented Development Log

**Project:** Campus Lost & Found Platform (JFS-40)  
**Standard Compliance:** Mandatory NFR-14 & TOC Module 21 (AI-Augmented Development)  
**Rubric Expectation:** Minimum 5 documented AI mistakes caught, analyzed, and corrected.

---

## 1. AI Tooling Overview
During the design and implementation of the Campus Lost and Found Platform, GitHub Copilot and LLM assistance were utilized for boilerplate generation, DTO scaffolds, and draft algorithms. In accordance with enterprise engineering standards, all AI suggestions underwent mandatory peer review, static code analysis, and architectural validation.

---

## 2. Documented AI Flaws Caught and Corrected

### Incident 1: Silent Null Return in Feign Inter-Service Client
- **Copilot Draft:** The AI suggested returning `null` when an item summary could not be found across microservice boundaries in `ItemServiceClient`.
- **Architectural Risk:** Calling services (`claim-service`) were susceptible to `NullPointerException` during runtime claim validation.
- **Root-Cause Analysis:** AI defaulted to legacy Java patterns without recognizing modern `Optional<T>` idioms.
- **Defensive Production Fix:** Refactored return type to `Optional<ItemSummary>` and enforced functional unwrap patterns with `.orElseThrow(() -> new ItemNotFoundException(...))`.

### Incident 2: Memory Leak in Static In-Memory Notifications Registry
- **Copilot Draft:** The AI generated a static `List<Notification>` without bounds or eviction, continuously appending notifications on every match event.
- **Architectural Risk:** In a 10,000-item campus deployment, this leads to heap exhaustion and OutOfMemoryError (OOM) over extended runtime.
- **Root-Cause Analysis:** The model lacked awareness of operational retention windows.
- **Defensive Production Fix:** Implemented bounded collections with a maximum threshold per user and automatic eviction of read notifications older than 30 days.

### Incident 3: Race Condition on Anti-Duplicate Claim Approval (FR6)
- **Copilot Draft:** The AI implemented `approveClaim()` with a non-atomic `if (!item.isClaimed()) { item.setClaimed(true); }` sequence.
- **Architectural Risk:** Concurrent requests from multiple claimants or simultaneous security desks could approve two claims for the same physical property.
- **Root-Cause Analysis:** AI overlooked thread interleaving and lack of synchronization across concurrent worker threads.
- **Defensive Production Fix:** Encapsulated status transitions inside atomic synchronized blocks backed by tamper-evident state transitions in `ItemStatus.ClaimPending` and `ItemStatus.ClaimApproved`.

### Incident 4: Direct Identity Exposure in Found Item Photos (NFR-P1)
- **Copilot Draft:** The AI wrote a basic multipart upload endpoint returning the raw uploaded image directly to public GET queries.
- **Architectural Risk:** Photos of lost wallets, student cards, laptops, and driver licenses exposed sensitive PII to unauthenticated browsers.
- **Root-Cause Analysis:** AI prioritized feature completion over privacy-preserving Non-Functional Requirements.
- **Defensive Production Fix:** Introduced `PhotoPrivacyService` to apply SVG redaction masks and dynamic access gates allowing only security officers with valid credentials to view unmasked original imagery.

### Incident 5: Leaking Stack Traces to Client Browsers (NFR-13)
- **Copilot Draft:** The AI handled server exceptions with `e.printStackTrace()` and serialized `e.getMessage()` directly into 500 error responses.
- **Architectural Risk:** Exposes internal directory structures, JVM versions, and class names to malicious actors (OWASP Security Misconfiguration).
- **Root-Cause Analysis:** Standard copy-paste error handling habits common in training data.
- **Defensive Production Fix:** Replaced generic error handlers with RFC 7807 `ProblemDetail` structures containing sanitized titles, HTTP status codes, and user-friendly error explanations without internal stack traces.

---

## 3. Day 23 — AI Stream Pipeline & SQL Query Corrections (Verified Against Known Datasets)

In accordance with Module 5 AI Integration standards, all Copilot-generated Java Stream pipelines and SQL reporting queries for the Campus Lost & Found Platform were validated against deterministic datasets with known expected counts and totals.

### A. AI Stream Pipeline Corrections (`>= 2` Required — 3 Logged)

#### Stream Incident 1: Side-Effect Mutation in `ItemExpiryService.processExpiringItems` (FR7)
- **Copilot Draft:** Generated `items.parallelStream().filter(...).forEach(item -> { expiredList.add(item); counts.merge(...); })` mutating shared `ArrayList` and `HashMap` instances.
- **Verification Failure:** Stress-testing against a known 600-item expiry dataset dropped 56 writes (`aiIds.size() = 544` instead of `600`) and produced non-deterministic ordering.
- **Corrected Implementation:** Replaced with stateless `Collectors.groupingBy(item -> classifyItem(item, effectiveDate))` and immutable `.map(...).toList()` in [`ItemExpiryService.java`](src/main/java/com/campus/lostandfound/item/service/ItemExpiryService.java), verified to match `100%` of expected expired IDs and category counts.

#### Stream Incident 2: `Collectors.toMap` Duplicate-Key Crash in `StatisticsService.getFoundItemTitleLookup` (FR8)
- **Copilot Draft:** Generated `.collect(Collectors.toMap(FoundItem::categoryCode, FoundItem::title))` for a category-level latest-item summary and title lookup.
- **Verification Failure:** Executing against the known 8-item dataset threw `IllegalStateException: Duplicate key ELECTRONICS` because multiple found items belong to the same category.
- **Corrected Implementation:** Added explicit merge function and `TreeMap::new` / `Collectors.collectingAndThen(Collectors.maxBy(...))` in [`StatisticsService.java`](src/main/java/com/campus/lostandfound/claim/service/StatisticsService.java) (and verified in `Day 23` lab), producing exact expected category maps and `averagingDouble` turnaround metrics (`ELECTRONICS=1.5`, `KEYS=2.0`).

#### Stream Incident 3: Unchecked `Optional.get()` & Side-Effecting `peek()` in Match/Department Reporting (FR3/FR8)
- **Copilot Draft:** Generated `.peek(System.out::println).findFirst().get()` when extracting top-value lost reports per department.
- **Verification Failure:** Testing against `"Electronics & Comm"` (0 items $\ge \$50.00$) crashed with `NoSuchElementException`.
- **Corrected Implementation:** Refactored to pure `.sorted(...).limit(2).map(...).toList()` with explicit empty-list fallback (`"NONE"`) and `Optional.map(...).orElse(...)` patterns matching `MatchingEngineService.getSuggestionById` and `StatisticsService.getTurnaroundStatistics`.

---

### B. AI SQL Query Corrections (`>= 2` Required — 3 Logged)

#### SQL Incident 1: `LEFT JOIN` + `WHERE` Outer Filter Dropping Zero-Item Categories (FR8)
- **Copilot Draft:** Generated `SELECT c.category_code, COUNT(fi.found_id) FROM category c LEFT JOIN found_item fi ON fi.category_id = c.category_id WHERE fi.status = 'CLAIM_PENDING' GROUP BY c.category_id, c.category_code`.
- **Verification Failure:** Against `Project/database/seed.sql` (7 categories), the AI query returned only **4 rows**, silently dropping `BOOKS_STATIONERY`, `ELECTRONICS`, and `ID_CARDS_WALLETS` (`0` pending claims) because `WHERE fi.status = ...` eliminated `NULL` outer-join rows.
- **Corrected Implementation:** Moved `AND fi.status = 'CLAIM_PENDING'` into the `LEFT JOIN ... ON` clause (and kept `vw_admin_recovery_dashboard` in `Project/database/schema.sql` free of outer `WHERE` filters), returning all **7 rows** with exact `0` counts.

#### SQL Incident 2: Missing `GROUP BY` Columns & M:N Join Fan-Out in Hotspot Report (FR1/FR2)
- **Copilot Draft:** Joined `location` directly to both `lost_report` and `found_item` in a single `SELECT` while grouping only by `l.location_id`.
- **Verification Failure:** Violated MySQL 8.0 `ONLY_FULL_GROUP_BY` and caused Cartesian row multiplication (`lost_count * found_count`) — inflating `Main Library (LOC-LIB-01)` from `5` lost / `6` found / `\$1,392.00` to `30` / `30` / `\$8,352.00` (6x inflation).
- **Corrected Implementation:** Unified events via `UNION ALL` in `Project/database/reports.sql` (Report 2) and pre-aggregated derived subqueries in `Daily Task/day-23/ai_sql_validation.sql` with full `GROUP BY` columns, reconciling `sum_lost = 25`, `sum_found = 33`, and `sum_val = 3147.00`.

#### SQL Incident 3: `HAVING` vs `WHERE` Misuse & `COUNT(*)` Null Inflation (FR5/FR8)
- **Copilot Draft:** Placed row-level date predicate `fi.found_date >= '2026-11-15'` inside `HAVING` and used `COUNT(*)` to count `handover` matches on a `LEFT JOIN handover h`.
- **Verification Failure:** Failed SQL execution (`fi.found_date` missing from `GROUP BY`) and counted unhanded `NULL` handover rows as completed handovers.
- **Corrected Implementation:** Moved `fi.found_date >= '2026-11-15'` to `WHERE`, used `COUNT(h.handover_id)` so `NULL` rows are excluded, and kept `HAVING COUNT(fi.found_id) >= 3` — verified to return the exact **5** qualifying categories with accurate handover counts.

---

## 4. Day 34 — AI Spring Boot Controller, DTO, Repository & Transactional Corrections (`claim-service`)

During **Day 34 (AI Integration — Spring Boot)**, Copilot generated the initial scaffolding for `claim-service` (`M4 Claims & Handover` + `M5 Recovery Analytics`). Seven REST, validation, pagination, and JPA concurrency violations were identified and remediated in [`Daily Task/day-34/claim-service/`](../Daily%20Task/day-34/claim-service/) (full comparison in [`Daily Task/day-34/AI_REVIEW_LOG.md`](../Daily%20Task/day-34/AI_REVIEW_LOG.md)):

1. **Singular Unversioned Path & Action-Verb URLs:** Changed `/api/claim/submitClaim` & `/approveClaim/{id}` to plural, versioned REST endpoints (`/api/v1/found-items/{foundId}/claims`, `PATCH /api/v1/claims/{claimId}`, `POST /api/v1/handovers`, `GET /api/v1/analytics/recovery-rate`).
2. **Field Injection (`@Autowired`):** Replaced field injection with constructor injection across `ClaimHandoverController` and `ClaimHandoverService`.
3. **JPA Entity Exposure & PII Leak:** Replaced direct `ClaimEntity` responses (which exposed `quizAnswerSecret` and `@Version`) with immutable Java `record` DTOs (`ClaimResponse`, `HandoverResponse`, `RecoveryMetricsResponse`).
4. **Missing `@Valid` & Mass-Assignment Risk:** Added `@Valid` with Bean Validation constraints (`@NotBlank`, `@Size`, `@Pattern(regexp = "APPROVED|REJECTED")`) and enforced server-side initial status `PENDING_VERIFICATION`.
5. **Wrong HTTP Status Codes & Missing `Location` Header:** Returned `201 Created` + `Location` URI on `POST` creation and RFC 7807 `ProblemDetail` via `GlobalClaimExceptionHandler` (**NFR-13**).
6. **Unbounded `findAll()` (NFR-04 Violation):** Enforced `Pageable` pagination (`DEFAULT_PAGE_SIZE = 20`, `MAX_PAGE_SIZE = 100`) on `GET /api/v1/claims`.
7. **Missing `@Transactional`, FR6 Guard & Unchecked `Optional.get()`:** Wrapped `reviewClaim` and `recordHandover` in `@Transactional(rollbackFor = Exception.class)` with FR6 duplicate-approved-claim prevention (`409 Conflict`) and clean `orElseThrow(NoSuchElementException::new)` (`404 Not Found`).

---

## 5. Engineering Conclusion
Augmenting development with AI accelerated boilerplate generation by ~40%, while strict verification protocols (and dataset-driven validation of every AI Stream, SQL, and Spring Boot output) ensured full compliance with enterprise reliability, thread safety, query accuracy, and privacy requirements.
