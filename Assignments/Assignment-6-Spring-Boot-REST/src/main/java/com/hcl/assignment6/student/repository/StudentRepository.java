package com.hcl.assignment6.student.repository;

import com.hcl.assignment6.student.entity.Student;
import com.hcl.assignment6.student.entity.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Student persistence and query operations.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByStudentCodeIgnoreCase(String studentCode);

    boolean existsByStudentCodeIgnoreCase(String studentCode);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByStudentCodeIgnoreCaseAndIdNot(String studentCode, Long id);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("""
            SELECT s FROM Student s
            WHERE (:department IS NULL OR LOWER(s.department) = LOWER(:department))
              AND (:status IS NULL OR s.status = :status)
              AND (:minMarks IS NULL OR s.marks >= :minMarks)
              AND (:keyword IS NULL OR
                   LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(s.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY s.id ASC
            """)
    List<Student> searchStudents(
            @Param("department") String department,
            @Param("status") StudentStatus status,
            @Param("minMarks") Integer minMarks,
            @Param("keyword") String keyword
    );
}
