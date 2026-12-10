-- Mock 4 SQL Lab: Schema Definition (Student, Course, Enrollment)
-- Compatible with SQLite 3 and standard SQL

PRAGMA foreign_keys = ON;

DROP VIEW IF EXISTS v_student_course_marks;
DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Student;

CREATE TABLE Student (
    student_id   INTEGER PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    email        VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE Course (
    course_id   INTEGER PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    credits     INTEGER NOT NULL CHECK (credits BETWEEN 1 AND 6)
);

CREATE TABLE Enrollment (
    enrollment_id INTEGER PRIMARY KEY,
    student_id    INTEGER NOT NULL,
    course_id     INTEGER NOT NULL,
    mark          INTEGER NOT NULL CHECK (mark BETWEEN 0 AND 100),
    enrolled_on   DATE NOT NULL,
    FOREIGN KEY (student_id) REFERENCES Student(student_id),
    FOREIGN KEY (course_id)  REFERENCES Course(course_id),
    UNIQUE (student_id, course_id)
);

-- Index to speed up lookups/joins by course_id
CREATE INDEX idx_enrollment_course ON Enrollment(course_id);

-- Named view for reusable student-course mark reporting
CREATE VIEW v_student_course_marks AS
SELECT s.student_id,
       s.student_name,
       c.course_name,
       e.mark
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c  ON e.course_id  = c.course_id;
