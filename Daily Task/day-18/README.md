# Day 18: Relational Database Concepts & Normalization (1NF $\rightarrow$ 3NF)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 5 (SQL & Database — Relational Database Concepts)  
**Deliverables:** `normalisation_workshop.md`, `campus_er_diagram.md`, `README.md`  
**Location:** `Daily Task/day-18/`

---

## 1. Deliverables Summary

1. **[`normalisation_workshop.md`](normalisation_workshop.md)** — Normalises the flat `college_registrations` spreadsheet (student, courses, faculty, fees in one row) step-by-step from **UNF $\rightarrow$ 1NF $\rightarrow$ 2NF $\rightarrow$ 3NF**, documents insertion/update/deletion anomalies, justifies all Primary, Candidate, and Foreign keys, draws the **Mermaid ER diagram**, and summarizes **RDBMS vs NoSQL** decision criteria.
2. **[`campus_er_diagram.md`](campus_er_diagram.md)** — Models all 10 Core DB Entities of **JFS-40 Campus Lost & Found Portal** (`role`, `app_user`, `category`, `location`, `lost_report`, `found_item`, `match_suggestion`, `claim`, `handover`, `notification`) plus the `user_role` M:N junction table in **3NF**, showing `1:1`, `1:N`, and `M:N` cardinalities and key justifications.
