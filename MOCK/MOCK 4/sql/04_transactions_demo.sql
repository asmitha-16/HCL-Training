-- Mock 4 SQL Lab: COMMIT and ROLLBACK Demonstration

-- Part A: Safe ROLLBACK test (undo accidental or experimental update)
BEGIN TRANSACTION;
UPDATE Enrollment
SET mark = 100
WHERE enrollment_id = 1003;
-- At this point mark appears as 100 inside the transaction.
ROLLBACK;
-- After ROLLBACK, mark is restored to 46.

-- Part B: Safe COMMIT test (persist valid new enrollment for Divya)
BEGIN TRANSACTION;
INSERT INTO Enrollment (enrollment_id, student_id, course_id, mark, enrolled_on)
VALUES (1007, 4, 104, 85, '2026-10-05');
COMMIT;
-- After COMMIT, enrollment 1007 is permanently saved.
