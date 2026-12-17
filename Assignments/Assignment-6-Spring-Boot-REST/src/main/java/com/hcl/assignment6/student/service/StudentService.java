package com.hcl.assignment6.student.service;

import com.hcl.assignment6.student.dto.CreateStudentRequest;
import com.hcl.assignment6.student.dto.PatchStudentRequest;
import com.hcl.assignment6.student.dto.StudentResponse;
import com.hcl.assignment6.student.dto.UpdateStudentRequest;
import com.hcl.assignment6.student.entity.StudentStatus;

import java.util.List;

/**
 * Service interface defining student management business operations.
 */
public interface StudentService {

    List<StudentResponse> getAllStudents(String department, StudentStatus status, Integer minMarks, String keyword);

    StudentResponse getStudentById(Long id);

    StudentResponse getStudentByCode(String studentCode);

    StudentResponse createStudent(CreateStudentRequest request);

    StudentResponse updateStudent(Long id, UpdateStudentRequest request);

    StudentResponse patchStudent(Long id, PatchStudentRequest request);

    void deleteStudent(Long id);
}
