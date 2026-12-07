# Day 18 — Campus Lost & Found Portal (JFS-40) 3NF ER Diagram & Key Justification

## 1. Core DB Entities (from Project Catalog — JFS-40)

Core entities specified for **Campus Lost & Found Portal (JFS-40)**:
- `role`
- `app_user`
- `category`
- `location`
- `lost_report`
- `found_item`
- `match_suggestion`
- `claim`
- `handover`
- `notification`

Plus junction table `user_role` to model the **M:N** relationship between `app_user` and `role` cleanly in 3NF!

---

## 2. Entity-Relationship Diagram (All Relationships & Cardinalities)

```mermaid
erDiagram
    ROLE ||--o{ USER_ROLE : "assigned via (1:N)"
    APP_USER ||--o{ USER_ROLE : "has roles (1:N)"

    APP_USER ||--o{ LOST_REPORT : "reports lost (1:N)"
    CATEGORY ||--o{ LOST_REPORT : "categorizes (1:N)"
    LOCATION ||--o{ LOST_REPORT : "last seen at (1:N)"

    APP_USER ||--o{ FOUND_ITEM : "logs found (1:N)"
    CATEGORY ||--o{ FOUND_ITEM : "categorizes (1:N)"
    LOCATION ||--o{ FOUND_ITEM : "discovered at (1:N)"

    LOST_REPORT ||--o{ MATCH_SUGGESTION : "candidate for (1:N)"
    FOUND_ITEM ||--o{ MATCH_SUGGESTION : "matched against (1:N)"

    FOUND_ITEM ||--o{ CLAIM : "claimed by (1:N)"
    LOST_REPORT |o--o{ CLAIM : "optionally links (0..1:N)"
    APP_USER ||--o{ CLAIM : "submitted by (1:N)"
    APP_USER |o--o{ CLAIM : "reviewed by officer (0..1:N)"

    CLAIM ||--o| HANDOVER : "fulfilled by (1:1)"
    FOUND_ITEM ||--o| HANDOVER : "custody released once (1:1)"
    APP_USER ||--o{ HANDOVER : "verified by officer (1:N)"

    APP_USER ||--o{ NOTIFICATION : "receives (1:N)"

    ROLE {
        int role_id PK
        varchar role_code UK
        varchar role_name
        varchar description
    }
    APP_USER {
        varchar user_id PK
        varchar username UK
        varchar full_name
        varchar email UK
        varchar phone
        varchar department
        varchar password_hash
        boolean is_active
        datetime created_at
    }
    USER_ROLE {
        varchar user_id PK,FK
        int role_id PK,FK
        datetime assigned_at
    }
    CATEGORY {
        int category_id PK
        varchar category_code UK
        varchar display_name
        int default_expiry_days
    }
    LOCATION {
        int location_id PK
        varchar location_code UK
        varchar building_name
        varchar floor_or_zone
        varchar custody_desk_ref
    }
    LOST_REPORT {
        varchar lost_id PK
        varchar reporter_user_id FK
        int category_id FK
        int location_id FK
        varchar title
        text description
        date lost_date
        varchar brand
        varchar color
        varchar distinctive_features
        decimal estimated_value
        varchar status
        datetime created_at
    }
    FOUND_ITEM {
        varchar found_id PK
        varchar finder_user_id FK
        int category_id FK
        int location_id FK
        varchar title
        text description
        date found_date
        varchar custody_locker_id
        varchar secret_verification_hint
        varchar masked_photo_url
        varchar status
        date expiry_date
        datetime created_at
    }
    MATCH_SUGGESTION {
        varchar suggestion_id PK
        varchar lost_id FK
        varchar found_id FK
        decimal match_score
        varchar confidence_level
        varchar rationale
        boolean is_dismissed
        datetime suggested_at
    }
    CLAIM {
        varchar claim_id PK
        varchar found_id FK
        varchar lost_id FK
        varchar claimant_user_id FK
        varchar reviewed_by_officer_id FK
        text quiz_answer_secret
        text proof_description
        varchar status
        varchar review_remarks
        datetime submitted_at
        datetime reviewed_at
    }
    HANDOVER {
        varchar handover_id PK
        varchar claim_id UK,FK
        varchar found_id UK,FK
        varchar officer_user_id FK
        varchar recipient_name
        varchar recipient_gov_id_no
        varchar signature_hash
        varchar locker_released
        text verification_notes
        datetime handover_timestamp
    }
    NOTIFICATION {
        varchar notification_id PK
        varchar recipient_user_id FK
        varchar title
        text message
        varchar notif_type
        varchar reference_id
        boolean is_read
        datetime created_at
    }
```

---

## 3. Relationship Cardinality & Key Justification Table (3NF Proof)

| Table | Relationship Type | Primary Key (PK) | Candidate Key(s) | Foreign Key(s) | 3NF Justification |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`role`** | `1:N` with `user_role` | `role_id` (surrogate `INT`) | `role_code` (`ADMIN`, `SECURITY_DESK`, `STUDENT`, `STAFF`) | — | Atomic attributes; every column depends solely on `role_id`. |
| **`app_user`** | `M:N` with `role`; `1:N` with `lost_report`, `found_item`, `claim`, `notification` | `user_id` (`VARCHAR(20)`) | `username`, `email` | — | No repeating role lists; user identity isolated from role metadata. |
| **`user_role`** | **M:N junction** (`app_user` $\leftrightarrow$ `role`) | `(user_id, role_id)` | — | `user_id` $\rightarrow$ `app_user`, `role_id` $\rightarrow$ `role` | Resolves M:N cleanly; prevents duplicating user rows per role. |
| **`category`** | `1:N` with `lost_report`, `found_item` | `category_id` (`INT`) | `category_code` | — | Eliminates transitive dependency `(category_code -> display_name, default_expiry_days)` from item tables. |
| **`location`** | `1:N` with `lost_report`, `found_item` | `location_id` (`INT`) | `location_code` | — | Eliminates transitive dependency `(location_code -> building_name, floor_or_zone, custody_desk_ref)`. |
| **`lost_report`** | `N:1` to `app_user`, `category`, `location`; `1:N` to `match_suggestion` | `lost_id` (`VARCHAR(20)`) | — | `reporter_user_id`, `category_id`, `location_id` | All descriptive attributes depend strictly on `lost_id`; no duplicated category/building info. |
| **`found_item`** | `N:1` to `app_user`, `category`, `location`; `1:1` to `handover` | `found_id` (`VARCHAR(20)`) | — | `finder_user_id`, `category_id`, `location_id` | Atomic attributes; `expiry_date` stored explicitly for configurable policy per intake. |
| **`match_suggestion`** | **M:N junction** (`lost_report` $\leftrightarrow$ `found_item`) | `suggestion_id` (`VARCHAR(20)`) | `(lost_id, found_id)` | `lost_id` $\rightarrow$ `lost_report`, `found_id` $\rightarrow$ `found_item` | Resolves M:N match candidates cleanly; unique pair `(lost_id, found_id)` prevents duplicate suggestions. |
| **`claim`** | `N:1` to `found_item`, `app_user`, optional `lost_report`; `1:1` to `handover` | `claim_id` (`VARCHAR(20)`) | — | `found_id`, `lost_id`, `claimant_user_id`, `reviewed_by_officer_id` | All verification answers & review metadata belong strictly to `claim_id`. |
| **`handover`** | **`1:1`** with `claim` and **`1:1`** with `found_item` | `handover_id` (`VARCHAR(20)`) | `claim_id`, `found_id` | `claim_id`, `found_id`, `officer_user_id` | `UNIQUE(claim_id)` and `UNIQUE(found_id)` enforce **FR6 (at most one approved handover per item)** at the DB constraint level. |
| **`notification`** | `N:1` to `app_user` | `notification_id` (`VARCHAR(20)`) | — | `recipient_user_id` $\rightarrow$ `app_user` | Normalized alert log; no repeating recipient lists. |
