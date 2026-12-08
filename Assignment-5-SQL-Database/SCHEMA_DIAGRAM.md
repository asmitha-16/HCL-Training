# Schema Diagram — `student_course_db`

## Entity-Relationship Diagram (Mermaid)

```mermaid
erDiagram
    Student ||--o{ Enrollment : "enrolls in"
    Course  ||--o{ Enrollment : "has"

    Student {
        INT student_id PK
        VARCHAR student_code UK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR department
        INT enrollment_year
    }

    Course {
        INT course_id PK
        VARCHAR course_code UK
        VARCHAR course_name
        INT credits
        VARCHAR instructor
    }

    Enrollment {
        INT enrollment_id PK
        INT student_id FK
        INT course_id FK
        DATE enrolled_date
        INT marks
    }
```

## Relationships & Constraints

- **`Student` (1) $\rightarrow$ `Enrollment` (0..N):** `Enrollment.student_id` references `Student.student_id` (`ON UPDATE CASCADE ON DELETE RESTRICT`).
- **`Course` (1) $\rightarrow$ `Enrollment` (0..N):** `Enrollment.course_id` references `Course.course_id` (`ON UPDATE CASCADE ON DELETE RESTRICT`).
- **Composite Uniqueness:** `UNIQUE (student_id, course_id)` prevents duplicate enrollment of the same student in the same course.
