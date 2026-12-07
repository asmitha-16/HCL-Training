# Day 18 — Normalisation Workshop (`college_registrations` UNF $\rightarrow$ 3NF) & RDBMS Guide

## 1. Flat Unnormalized Spreadsheet (`college_registrations` — UNF)

Consider a legacy flat spreadsheet exported from an administration portal where each row captures a student, all their registered courses, faculty details, and fees in a single row:

| reg_row_id | student_id | student_name | student_email | dept_code | dept_name | dept_building | course_codes | course_titles | credits | faculty_ids | faculty_names | faculty_offices | semester | fee_tier | total_fee_inr | payment_status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | S101 | Asmitha B | asmitha@bitsathy.ac.in | CS | Computer Science | Block A | CS301, CS305 | DBMS, Java Full Stack | 4, 4 | F01, F02 | Dr. Kavitha, Prof. Arun | A-204, A-209 | 2026-ODD | REGULAR | 12000.00 | PAID |
| 2 | S102 | Rahul S | rahul@bitsathy.ac.in | EC | Electronics | Block B | CS301 | DBMS | 4 | F01 | Dr. Kavitha | A-204 | 2026-ODD | REGULAR | 6000.00 | PENDING |
| 3 | S103 | Priya M | priya@bitsathy.ac.in | CS | Computer Science | Block A | CS305, MA201 | Java Full Stack, Linear Algebra | 4, 3 | F02, F03 | Prof. Arun, Dr. Meera | A-209, C-102 | 2026-ODD | SCHOLAR | 8500.00 | PAID |

### Why UNF Fails (Anomalies)
1. **Repeating Groups (Violates 1NF):** `course_codes`, `course_titles`, `credits`, `faculty_ids`, `faculty_names` store comma-separated lists. Cannot easily query "all students enrolled in `CS301`" with an index or enforce foreign keys.
2. **Insertion Anomaly:** Cannot add a new course (`CS401 - Cloud Computing`) or a newly hired faculty member unless at least one student registers for it.
3. **Update Anomaly:** If `Dr. Kavitha` moves from office `A-204` to `A-310`, or `Computer Science` changes building, multiple duplicate rows must be updated; missing one causes inconsistent data.
4. **Deletion Anomaly:** If student `S102` drops out and their row is deleted, we may lose the only record of a department/course/faculty mapping if no other student took it.

---

## 2. Step 1 — First Normal Form (1NF)

**Rules for 1NF:**
- Every attribute holds a single **atomic** value (no comma-separated lists or repeating groups).
- Every row is uniquely identifiable by a **Primary Key**.

### `registrations_1nf`
**Composite Primary Key:** `(student_id, course_code, semester)`  
**Candidate Keys:** `(student_email, course_code, semester)`

| student_id | student_name | student_email | dept_code | dept_name | dept_building | course_code | course_title | credits | faculty_id | faculty_name | faculty_office | semester | fee_tier | course_fee_inr | payment_status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| S101 | Asmitha B | asmitha@bitsathy.ac.in | CS | Computer Science | Block A | CS301 | DBMS | 4 | F01 | Dr. Kavitha | A-204 | 2026-ODD | REGULAR | 6000.00 | PAID |
| S101 | Asmitha B | asmitha@bitsathy.ac.in | CS | Computer Science | Block A | CS305 | Java Full Stack | 4 | F02 | Prof. Arun | A-209 | 2026-ODD | REGULAR | 6000.00 | PAID |
| S102 | Rahul S | rahul@bitsathy.ac.in | EC | Electronics | Block B | CS301 | DBMS | 4 | F01 | Dr. Kavitha | A-204 | 2026-ODD | REGULAR | 6000.00 | PENDING |
| S103 | Priya M | priya@bitsathy.ac.in | CS | Computer Science | Block A | CS305 | Java Full Stack | 4 | F02 | Prof. Arun | A-209 | 2026-ODD | SCHOLAR | 4500.00 | PAID |
| S103 | Priya M | priya@bitsathy.ac.in | CS | Computer Science | Block A | MA201 | Linear Algebra | 3 | F03 | Dr. Meera | C-102 | 2026-ODD | SCHOLAR | 4000.00 | PAID |

**Remaining Problem (Partial Dependencies):**
The PK is `(student_id, course_code, semester)`, yet:
- `student_name`, `student_email`, `dept_code`, `dept_name`, `dept_building` depend **only on `student_id`**.
- `course_title`, `credits` depend **only on `course_code`**.
- `faculty_id`, `faculty_name`, `faculty_office` depend on `(course_code, semester)` (the offering), not on `student_id`.

---

## 3. Step 2 — Second Normal Form (2NF)

**Rules for 2NF:**
- Must be in **1NF**.
- **No partial dependencies**: every non-key attribute must depend on the **entire** primary key.

We decompose `registrations_1nf` by functional dependency:

1. **`students_2nf`**: `PK(student_id)`, Candidate Key: `UNIQUE(student_email)`
   - `(student_id, student_name, student_email, dept_code, dept_name, dept_building, fee_tier)`
2. **`courses`**: `PK(course_code)`
   - `(course_code, course_title, credits, standard_fee_inr)`
3. **`course_offerings_2nf`**: `PK(offering_id)` or `UNIQUE(course_code, semester)`
   - `(offering_id, course_code [FK], semester, faculty_id, faculty_name, faculty_office)`
4. **`registrations`**: `PK(registration_id)`, Candidate Key: `UNIQUE(student_id, offering_id)`
   - `(registration_id, student_id [FK], offering_id [FK], registered_at, charged_fee_inr, payment_status)`

**Remaining Problem (Transitive Dependencies):**
- In `students_2nf`: `student_id` $\rightarrow$ `dept_code` $\rightarrow$ `(dept_name, dept_building)`.
- In `course_offerings_2nf`: `offering_id` $\rightarrow$ `faculty_id` $\rightarrow$ `(faculty_name, faculty_office)`.
- In `students_2nf`: `student_id` $\rightarrow$ `fee_tier` $\rightarrow$ `discount_pct` (if fee tier rules are stored).

---

## 4. Step 3 — Third Normal Form (3NF)

**Rules for 3NF:**
- Must be in **2NF**.
- **No transitive dependencies**: non-key attributes depend *only* on the primary key ("the key, the whole key, and nothing but the key").

### Final 3NF Relational Schema

| Table | Primary Key | Candidate Key(s) | Foreign Key(s) | Non-Key Attributes |
| :--- | :--- | :--- | :--- | :--- |
| **`departments`** | `dept_code` | `dept_name` | — | `dept_name`, `building_name` |
| **`fee_tiers`** | `fee_tier_code` | — | — | `tier_label`, `discount_percent` |
| **`students`** | `student_id` | `student_email` | `dept_code` $\rightarrow$ `departments`, `fee_tier_code` $\rightarrow$ `fee_tiers` | `student_name`, `student_email`, `admission_year` |
| **`faculty`** | `faculty_id` | `faculty_email` | `dept_code` $\rightarrow$ `departments` | `faculty_name`, `faculty_email`, `office_room` |
| **`courses`** | `course_code` | `course_title` | `dept_code` $\rightarrow$ `departments` | `course_title`, `credits`, `base_fee_inr` |
| **`course_offerings`** | `offering_id` | `(course_code, semester)` | `course_code` $\rightarrow$ `courses`, `faculty_id` $\rightarrow$ `faculty` | `semester`, `max_seats` |
| **`registrations`** | `registration_id` | `(student_id, offering_id)` | `student_id` $\rightarrow$ `students`, `offering_id` $\rightarrow$ `course_offerings` | `registered_at`, `final_fee_inr`, `payment_status` |

Notice how `registrations` acts as an **M:N junction table** resolving the many-to-many relationship between `students` and `course_offerings`!

---

## 5. ER Diagram — Normalized `college_registrations` (3NF)

```mermaid
erDiagram
    DEPARTMENTS ||--o{ STUDENTS : "enrolls (1:N)"
    DEPARTMENTS ||--o{ FACULTY : "employs (1:N)"
    DEPARTMENTS ||--o{ COURSES : "offers (1:N)"
    FEE_TIERS ||--o{ STUDENTS : "classifies (1:N)"
    COURSES ||--o{ COURSE_OFFERINGS : "scheduled as (1:N)"
    FACULTY ||--o{ COURSE_OFFERINGS : "teaches (1:N)"
    STUDENTS ||--o{ REGISTRATIONS : "submits (1:N)"
    COURSE_OFFERINGS ||--o{ REGISTRATIONS : "receives (1:N)"

    DEPARTMENTS {
        varchar dept_code PK
        varchar dept_name UK
        varchar building_name
    }
    FEE_TIERS {
        varchar fee_tier_code PK
        varchar tier_label
        decimal discount_percent
    }
    STUDENTS {
        varchar student_id PK
        varchar student_name
        varchar student_email UK
        varchar dept_code FK
        varchar fee_tier_code FK
    }
    FACULTY {
        varchar faculty_id PK
        varchar faculty_name
        varchar faculty_email UK
        varchar office_room
        varchar dept_code FK
    }
    COURSES {
        varchar course_code PK
        varchar course_title UK
        int credits
        decimal base_fee_inr
        varchar dept_code FK
    }
    COURSE_OFFERINGS {
        int offering_id PK
        varchar course_code FK
        varchar semester
        varchar faculty_id FK
        int max_seats
    }
    REGISTRATIONS {
        int registration_id PK
        varchar student_id FK
        int offering_id FK
        datetime registered_at
        decimal final_fee_inr
        varchar payment_status
    }
```

---

## 6. When to Use RDBMS vs NoSQL

| Criteria | Choose **RDBMS** (MySQL / PostgreSQL) | Choose **NoSQL** (MongoDB / Redis / DynamoDB) |
| :--- | :--- | :--- |
| **Data Structure** | Well-defined schema with clear relationships (`1:1`, `1:N`, `M:N`) | Evolving / polymorphic documents or key-value blobs |
| **Consistency** | Strict **ACID** transactions (e.g., atomic claim lock, fee payments) | Eventual consistency or high write throughput |
| **Queries** | Ad-hoc multi-table `JOIN`s, `GROUP BY` aggregations, constraints | Simple key lookup or pre-joined document fetches |
| **Campus Lost & Found Fit** | **Core entities (`app_user`, `lost_report`, `found_item`, `claim`, `handover`)** require ACID locking (FR6), FK integrity, and 3NF reporting | Optional future use: Redis session cache or raw S3/blob image storage |
