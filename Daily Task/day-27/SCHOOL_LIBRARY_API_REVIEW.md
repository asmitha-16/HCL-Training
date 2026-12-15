# Day 27 — School Library REST API Design & Endpoint Critique

**Curriculum Focus:** REST Design Principles (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`, status codes `200`/`201`/`204`/`400`/`401`/`403`/`404`/`409`/`422`/`500`, plural resource nouns, `/api/v1` versioning, safety, idempotency, statelessness, HATEOAS).

---

## Part 1: Clean REST API Design — School Library (`/api/v1`)

### Core Resources
- **Books** (`/api/v1/books`)
- **Members** (`/api/v1/members`)
- **Loans / Checkouts** (`/api/v1/loans`, nested `/api/v1/members/{memberId}/loans`)
- **Reservations** (`/api/v1/books/{bookId}/reservations`)

### School Library REST Endpoint Specification

| Resource | Method | URL | Safe? | Idempotent? | Request / Query Params | Response Payload | Status Codes |
| :--- | :---: | :--- | :---: | :---: | :--- | :--- | :--- |
| **Books Collection** | `GET` | `/api/v1/books?title=&author=&category=&page=0&size=20` | Yes | Yes | Optional filter/pagination query params | Paginated list of book summaries + `_links` | `200 OK`, `400 Bad Request` |
| **Book Item** | `GET` | `/api/v1/books/{bookId}` | Yes | Yes | Path: `bookId` | Full book resource + HATEOAS `_links` (`self`, `reservations`) | `200 OK`, `404 Not Found` |
| **Create Book** | `POST` | `/api/v1/books` | No | No | JSON `{isbn, title, author, category, totalCopies}` | Created book + `Location: /api/v1/books/{id}` | `201 Created`, `400`, `409 Conflict` (dup ISBN), `422` |
| **Replace Book** | `PUT` | `/api/v1/books/{bookId}` | No | Yes | Full book JSON representation | Updated book resource | `200 OK`, `400`, `404`, `422` |
| **Partial Update Book** | `PATCH` | `/api/v1/books/{bookId}` | No | Yes* | Partial fields `{availableCopies}` or `{shelfCode}` | Updated book resource | `200 OK`, `400`, `404`, `422` |
| **Delete Book** | `DELETE` | `/api/v1/books/{bookId}` | No | Yes | Path: `bookId` | Empty body | `204 No Content`, `404`, `409` (active loans exist) |
| **Member Profile** | `GET` | `/api/v1/members/{memberId}` | Yes | Yes | Path: `memberId` | Member DTO (no password hash) | `200 OK`, `401`, `403`, `404` |
| **Member Loans** | `GET` | `/api/v1/members/{memberId}/loans?status=ACTIVE` | Yes | Yes | Optional `status` filter | Member's loan records | `200 OK`, `404` |
| **Borrow Book (Loan)** | `POST` | `/api/v1/loans` | No | No | `{bookId, memberId, dueDate}` | Created loan + `Location: /api/v1/loans/{loanId}` | `201 Created`, `404`, `409` (no copies available), `422` |
| **Return Book** | `PATCH` | `/api/v1/loans/{loanId}` | No | Yes | `{status: "RETURNED", returnedAt}` | Updated loan resource | `200 OK`, `404`, `409` (already returned) |

#### HATEOAS Example (`GET /api/v1/books/BK-101`)
```json
{
  "id": "BK-101",
  "isbn": "978-0134685991",
  "title": "Effective Java",
  "availableCopies": 3,
  "_links": {
    "self": { "href": "/api/v1/books/BK-101" },
    "collection": { "href": "/api/v1/books" },
    "reserve": { "href": "/api/v1/books/BK-101/reservations", "method": "POST" }
  }
}
```

---

## Part 2: Critique & Fix of 10 Badly Designed Endpoints

| # | Bad Endpoint | Violations Identified | Fixed RESTful Endpoint & Status Codes |
| :-: | :--- | :--- | :--- |
| **1** | `GET /deleteBook?id=5` | Uses **safe/idempotent** `GET` for a destructive mutation (browser prefetching/crawlers can delete books!); verb `delete` in URI; singular noun; query param instead of path ID. | `DELETE /api/v1/books/5` $\rightarrow$ **`204 No Content`** (or `404 Not Found`) |
| **2** | `POST /getAllBooks` | Uses non-idempotent `POST` for a read-only query; verb `getAll` in URI; cannot be HTTP-cached; unversioned. | `GET /api/v1/books?page=0&size=20` $\rightarrow$ **`200 OK`** |
| **3** | `GET /book/create?title=Clean+Code` | Mutates server state via `GET`; leaks payload into URL/server logs; singular `book`; verb `create` in URI. | `POST /api/v1/books` (JSON body) $\rightarrow$ **`201 Created`** + `Location: /api/v1/books/{id}` |
| **4** | `PUT /books/5/borrowBook` | Verb `borrowBook` in URI; `PUT` is for full resource replacement, whereas borrowing creates a **new `Loan` resource**. | `POST /api/v1/loans` (`{bookId: 5, memberId: ...}`) $\rightarrow$ **`201 Created`** + `Location` |
| **5** | `POST /api/v1/UpdateMemberEmail` | RPC-style PascalCase verb in URI; uses `POST` instead of `PATCH` for partial field update; omits member resource ID from URL. | `PATCH /api/v1/members/{memberId}` (`{"email": "..."}`) $\rightarrow$ **`200 OK`** |
| **6** | `DELETE /books/all` | Dangerous bulk-wipe endpoint without scoped authorization or collection semantics; treats `all` as an ID. | Remove bulk delete; delete individual resource `DELETE /api/v1/books/{bookId}` (**`204`**) or require `403 Forbidden` admin archive job `POST /api/v1/archive-batches`. |
| **7** | `GET /api/v1/books/999` returning `200 OK {"error":"not found"}` | Violates HTTP status semantics (`200 OK` masks failure, breaking HTTP clients, caches, and monitors). | `GET /api/v1/books/999` $\rightarrow$ **`404 Not Found`** with RFC 7807 `application/problem+json` |
| **8** | `POST /api/v1/loans` returning `200 OK` with no `Location` | Creation should return `201 Created` and a `Location` header pointing to the newly created resource URI. | `POST /api/v1/loans` $\rightarrow$ **`201 Created`** + `Location: /api/v1/loans/{loanId}` |
| **9** | `PATCH /api/v1/books` (missing `{bookId}`, updates multiple rows) | `PATCH` on collection without target identifier or batch contract violates resource addressing. | `PATCH /api/v1/books/{bookId}` $\rightarrow$ **`200 OK`** (or `400`/`422` if body invalid) |
| **10** | `POST /api/v1/books/5/return?user=12` | Action verb `return` on `books` instead of updating the `Loan` resource state; passes state via query param and ignores conflict check if already returned. | `PATCH /api/v1/loans/{loanId}` (`{"status":"RETURNED"}`) $\rightarrow$ **`200 OK`** (or **`409 Conflict`** if already returned) |
