package com.hcl.assignment6.student.dto;

import com.hcl.assignment6.student.entity.Student;
import com.hcl.assignment6.student.entity.StudentStatus;
import org.springframework.stereotype.Component;

/**
 * Maps between Student JPA entities and REST API DTOs.
 */
@Component
public class StudentMapper {

    public Student toEntity(CreateStudentRequest request) {
        return new Student(
                request.studentCode().strip().toUpperCase(),
                request.fullName().strip(),
                request.email().strip().toLowerCase(),
                request.department().strip(),
                request.enrollmentYear(),
                request.marks(),
                request.status() != null ? request.status() : StudentStatus.ACTIVE
        );
    }

    public void applyFullUpdate(Student entity, UpdateStudentRequest request) {
        entity.setStudentCode(request.studentCode().strip().toUpperCase());
        entity.setFullName(request.fullName().strip());
        entity.setEmail(request.email().strip().toLowerCase());
        entity.setDepartment(request.department().strip());
        entity.setEnrollmentYear(request.enrollmentYear());
        entity.setMarks(request.marks());
        entity.setStatus(request.status());
    }

    public void applyPatch(Student entity, PatchStudentRequest request) {
        if (request.fullName() != null) {
            entity.setFullName(request.fullName().strip());
        }
        if (request.email() != null) {
            entity.setEmail(request.email().strip().toLowerCase());
        }
        if (request.department() != null) {
            entity.setDepartment(request.department().strip());
        }
        if (request.enrollmentYear() != null) {
            entity.setEnrollmentYear(request.enrollmentYear());
        }
        if (request.marks() != null) {
            entity.setMarks(request.marks());
        }
        if (request.status() != null) {
            entity.setStatus(request.status());
        }
    }

    public StudentResponse toResponse(Student entity) {
        return new StudentResponse(
                entity.getId(),
                entity.getStudentCode(),
                entity.getFullName(),
                entity.getEmail(),
                entity.getDepartment(),
                entity.getEnrollmentYear(),
                entity.getMarks(),
                computeGrade(entity.getMarks()),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private String computeGrade(Integer marks) {
        if (marks == null) {
            return "N/A";
        }
        if (marks >= 90) {
            return "A+";
        }
        if (marks >= 80) {
            return "A";
        }
        if (marks >= 70) {
            return "B";
        }
        if (marks >= 60) {
            return "C";
        }
        if (marks >= 50) {
            return "D";
        }
        return "F";
    }
}
