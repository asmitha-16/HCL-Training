# Day 27: REST Design Principles (Resources, Verbs, Idempotency, Status Codes, HATEOAS)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 6 (RESTful Architecture & API Design)  
**Deliverables:** `SCHOOL_LIBRARY_API_REVIEW.md`, `CAMPUS_LOST_FOUND_API_DESIGN.md`, `README.md`  
**Location:** `Daily Task/day-27/`

---

## 1. Deliverables Summary

1. **[`SCHOOL_LIBRARY_API_REVIEW.md`](SCHOOL_LIBRARY_API_REVIEW.md)**:
   - Full `/api/v1` REST API specification for a **School Library** (`books`, `members`, `loans`, `reservations`) with safety/idempotency classification, status codes (`200`–`500`), and HATEOAS `_links`.
   - Detailed **critique and RESTful fix of 10 badly designed endpoints** (e.g., `GET /deleteBook?id=5` $\rightarrow$ `DELETE /api/v1/books/5` `204 No Content`).
2. **[`CAMPUS_LOST_FOUND_API_DESIGN.md`](CAMPUS_LOST_FOUND_API_DESIGN.md)**:
   - Complete **24-endpoint `/api/v1` API Design Table** for **Campus Lost & Found Portal (JFS-40)** extending `Project/openapi.json` across Auth, Intake (FR1/FR2), Matching (FR3), Claims (FR4/FR6), Handovers (FR5), 60-Day Expiry (FR7), Analytics (FR8), Notifications, and Audit Trail (NFR-P3).
   - Migration table showing how legacy verb endpoints (`/api/claims/approve`, `/api/expiry/scan`) become clean resource-oriented REST endpoints.
