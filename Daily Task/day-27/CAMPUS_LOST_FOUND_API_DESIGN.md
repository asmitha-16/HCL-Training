# Day 27 — Campus Lost & Found Portal (JFS-40): Complete REST API Design Table

**Project:** Campus Lost & Found Portal (JFS-40)  
**Base Version Prefix:** `/api/v1` (Stateless JWT Bearer authentication; RFC 7807 `application/problem+json` error payloads)  
**Compliance:** Extends the project's existing Sample REST Endpoints (`Project/openapi.json` & `ApiRouter.java`) into a standardized, resource-oriented `/api/v1` API contract adhering strictly to HTTP verb semantics, idempotency, plural nouns, and status-code rules.

---

## 1. Full Project REST API Design Table

| # | Resource & FR | Method | URL (`/api/v1/...`) | Safe / Idempotent | Role / Auth | Request (Query / Body) | Response Payload & Headers | Status Codes |
| :-: | :--- | :---: | :--- | :---: | :---: | :--- | :--- | :--- |
| **1** | **Auth Session** | `POST` | `/api/v1/auth/sessions` | No / No | Public | `{"username","password"}` | `{"token","userId","role","expiresAt"}` | `201 Created`, `400`, `401` |
| **2** | **Categories** | `GET` | `/api/v1/categories` | Yes / Yes | Any Auth | — | List of `Category` + verification questions | `200 OK` |
| **3** | **Locations** | `GET` | `/api/v1/locations` | Yes / Yes | Any Auth | Optional `?building=` | List of campus `Location` & desks | `200 OK` |
| **4** | **Lost Reports (FR1)** | `GET` | `/api/v1/lost-reports` | Yes / Yes | Any Auth | `?category=&status=&keyword=&page=&size=` | Paginated `LostReportResponse[]` | `200 OK`, `400` |
| **5** | **Lost Report By ID (FR1)** | `GET` | `/api/v1/lost-reports/{lostId}` | Yes / Yes | Any Auth | Path `lostId` | `LostReportResponse` + `_links` | `200 OK`, `404` |
| **6** | **Create Lost Report (FR1)** | `POST` | `/api/v1/lost-reports` | No / No | Student/Staff | `CreateLostReportRequest` | `LostReportResponse` + `Location` | `201 Created`, `400`, `422` |
| **7** | **Replace Lost Report (FR1)** | `PUT` | `/api/v1/lost-reports/{lostId}` | No / Yes | Owner/Admin | `UpdateLostReportRequest` | Updated `LostReportResponse` | `200 OK`, `400`, `403`, `404`, `422` |
| **8** | **Update Lost Status (FR1)** | `PATCH` | `/api/v1/lost-reports/{lostId}` | No / Yes | Owner/Security | `{"status":"CLOSED"}` | Updated `LostReportResponse` | `200 OK`, `404`, `409` |
| **9** | **Delete Lost Report (FR1)** | `DELETE` | `/api/v1/lost-reports/{lostId}` | No / Yes | Owner/Admin | Path `lostId` | Empty body | `204 No Content`, `403`, `404`, `409` |
| **10** | **Found Items (FR2, NFR-P1)** | `GET` | `/api/v1/found-items` | Yes / Yes | Any Auth | `?category=&status=&location=&keyword=` | `FoundItemResponse[]` (masked unless Security) | `200 OK`, `400` |
| **11** | **Found Item By ID (FR2)** | `GET` | `/api/v1/found-items/{foundId}` | Yes / Yes | Any Auth | Path `foundId` | `FoundItemResponse` + `_links` | `200 OK`, `404` |
| **12** | **Log Found Item (FR2)** | `POST` | `/api/v1/found-items` | No / No | Student/Security | `CreateFoundItemRequest` (with locker & hint) | `FoundItemResponse` + `Location` | `201 Created`, `400`, `422` |
| **13** | **Update Found Item (FR2)** | `PUT` | `/api/v1/found-items/{foundId}` | No / Yes | Security/Admin | `UpdateFoundItemRequest` | Updated `FoundItemResponse` | `200 OK`, `403`, `404`, `422` |
| **14** | **Delete Found Item (FR2)** | `DELETE` | `/api/v1/found-items/{foundId}` | No / Yes | Admin | Path `foundId` | Empty body | `204 No Content`, `403`, `404`, `409` |
| **15** | **Match Suggestions (FR3, NFR-P2)** | `GET` | `/api/v1/lost-reports/{lostId}/matches` | Yes / Yes | Any Auth | `?minScore=0.30` | `MatchResultsPayload` (`executionTimeMs < 1000`) | `200 OK`, `404` |
| **16** | **Submit Claim (FR4)** | `POST` | `/api/v1/found-items/{foundId}/claims` | No / No | Student/Staff | `SubmitClaimRequest` (answers + proof) | `ClaimResponse` + `Location` | `201 Created`, `404`, `409` (item unavailable), `422` |
| **17** | **List Claims (FR4)** | `GET` | `/api/v1/claims` | Yes / Yes | Auth (RBAC) | `?status=&foundId=&claimantId=` | `ClaimResponse[]` | `200 OK`, `401`, `403` |
| **18** | **Approve / Reject Claim (FR6)** | `PATCH` | `/api/v1/claims/{claimId}` | No / Yes | Security Desk | `{"status":"APPROVED" \| "REJECTED","reviewRemarks"}` | Updated `ClaimResponse` | `200 OK`, `403`, `404`, **`409 Conflict`** (FR6 double-approval guard), `422` |
| **19** | **Record Handover (FR5)** | `POST` | `/api/v1/handovers` | No / No | Security Desk | `{"claimId","recipientGovIdNo","signatureHash","lockerReleased"}` | `HandoverResponse` + `Location` | `201 Created`, `403`, `404`, `409`, `422` |
| **20** | **List Handovers (FR5)** | `GET` | `/api/v1/handovers` | Yes / Yes | Security/Admin | `?officerId=` | `HandoverResponse[]` | `200 OK`, `403` |
| **21** | **Trigger 60-Day Expiry Batch (FR7)** | `POST` | `/api/v1/expiry-batches` | No / No | Admin | `{"scanDate":"2026-12-15"}` | `ExpiryBatchManifest` + `Location` | `201 Created`, `403`, `422` |
| **22** | **Recovery Rate Analytics (FR8)** | `GET` | `/api/v1/analytics/recovery-rate` | Yes / Yes | Admin | Optional `?category=` | `RecoveryRateMetrics` | `200 OK`, `403` |
| **23** | **Notifications** | `GET` / `PATCH` | `/api/v1/notifications/{id}` | Yes / Yes | Owner | `PATCH {"isRead":true}` | `NotificationResponse` | `200 OK`, `403`, `404` |
| **24** | **Tamper-Evident Audit (NFR-P3)** | `GET` | `/api/v1/audit-logs` | Yes / Yes | Admin/Security | `?entityType=&entityId=` | `AuditLogEntry[]` | `200 OK`, `403` |

---

## 2. Standardization Improvements Over Initial Prototype Endpoints

| Legacy Prototype (`ApiRouter.java`) | REST Design Issue | Day 27 Standardized `/api/v1` Endpoint |
| :--- | :--- | :--- |
| `POST /api/claims/approve` & `POST /api/claims/reject` | Action verbs (`approve`, `reject`) in URL; should be a state transition on the `claims` resource. | `PATCH /api/v1/claims/{claimId}` with `{"status":"APPROVED"}` (`409 Conflict` if FR6 guard trips) |
| `POST /api/handover` | Singular resource noun `handover`, unversioned. | `POST /api/v1/handovers` (`201 Created` + `Location: /api/v1/handovers/{id}`) |
| `POST /api/expiry/scan` | Action verb `scan`; creates a donation batch manifest resource. | `POST /api/v1/expiry-batches` (`201 Created` + `Location: /api/v1/expiry-batches/{batchId}`) |
| `GET /api/stats` | Unversioned abbreviation `stats`. | `GET /api/v1/analytics/recovery-rate` (`200 OK`) |

---

## 3. Standard Status Code Policy (`campus_lost_found`)

- **`200 OK`**: Successful `GET`, `PUT`, or `PATCH`.
- **`201 Created`**: Successful `POST` creating a resource, always paired with `Location: /api/v1/<resource>/{id}`.
- **`204 No Content`**: Successful `DELETE` with empty body.
- **`400 Bad Request`**: Malformed JSON, missing required field, invalid date/enum format.
- **`401 Unauthorized`**: Missing or invalid JWT Bearer token.
- **`403 Forbidden`**: Authenticated user lacks RBAC role (e.g., Student calling `PATCH /api/v1/claims/{id}` or `GET /api/v1/analytics/recovery-rate`).
- **`404 Not Found`**: Resource ID does not exist (`lostId`, `foundId`, `claimId`).
- **`409 Conflict`**: Business-rule state conflict — e.g., **FR6** duplicate claim approval attempt or deleting an item with active claims.
- **`422 Unprocessable Entity`**: Syntactically valid JSON that fails domain validation (e.g., `expiryDate < foundDate` or `estimatedValue < 0`).
- **`500 Internal Server Error`**: Sanitized RFC 7807 `ProblemDetail` without stack trace exposure (NFR-13).
