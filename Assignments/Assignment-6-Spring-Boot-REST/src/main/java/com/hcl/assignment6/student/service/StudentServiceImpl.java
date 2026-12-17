package com.hcl.assignment6.student.service;

import com.hcl.assignment6.student.dto.CreateStudentRequest;
import com.hcl.assignment6.student.dto.PatchStudentRequest;
import com.hcl.assignment6.student.dto.StudentMapper;
import com.hcl.assignment6.student.dto.StudentResponse;
import com.hcl.assignment6.student.dto.UpdateStudentRequest;
import com.hcl.assignment6.student.entity.Student;
import com.hcl.assignment6.student.entity.StudentStatus;
import com.hcl.assignment6.student.exception.DuplicateResourceException;
import com.hcl.assignment6.student.exception.InvalidPatchRequestException;
import com.hcl.assignment6.student.exception.ResourceNotFoundException;
import com.hcl.assignment6.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic implementation for managing student records.
 */
@Service
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    public StudentServiceImpl(StudentRepository studentRepository, StudentMapper studentMapper) {
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
    }

    @Override
    public List<StudentResponse> getAllStudents(
            String department,
            StudentStatus status,
            Integer minMarks,
            String keyword
    ) {
        String normalizedDept = normalizeBlankToNull(department);
        String normalizedKeyword = normalizeBlankToNull(keyword);
        return studentRepository.searchStudents(normalizedDept, status, minMarks, normalizedKeyword)
                .stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    @Override
    public StudentResponse getStudentById(Long id) {
        Student student = findEntityById(id);
        return studentMapper.toResponse(student);
    }

    @Override
    public StudentResponse getStudentByCode(String studentCode) {
        String normalizedCode = studentCode == null ? "" : studentCode.strip();
        Student student = studentRepository.findByStudentCodeIgnoreCase(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with studentCode: " + normalizedCode));
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        String normalizedCode = request.studentCode().strip().toUpperCase();
        String normalizedEmail = request.email().strip().toLowerCase();

        if (studentRepository.existsByStudentCodeIgnoreCase(normalizedCode)) {
            throw new DuplicateResourceException("Student code already exists: " + normalizedCode);
        }
        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email already registered: " + normalizedEmail);
        }

        Student student = studentMapper.toEntity(request);
        Student saved = studentRepository.save(student);
        return studentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long id, UpdateStudentRequest request) {
        Student existing = findEntityById(id);
        String normalizedCode = request.studentCode().strip().toUpperCase();
        String normalizedEmail = request.email().strip().toLowerCase();

        if (studentRepository.existsByStudentCodeIgnoreCaseAndIdNot(normalizedCode, id)) {
            throw new DuplicateResourceException("Student code already belongs to another student: " + normalizedCode);
        }
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateResourceException("Email already belongs to another student: " + normalizedEmail);
        }

        studentMapper.applyFullUpdate(existing, request);
        Student saved = studentRepository.save(existing);
        return studentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public StudentResponse patchStudent(Long id, PatchStudentRequest request) {
        if (request.hasNoUpdates()) {
            throw new InvalidPatchRequestException(
                    "PATCH request must specify at least one updatable field (fullName, email, department, enrollmentYear, marks, status)");
        }

        Student existing = findEntityById(id);
        if (request.email() != null) {
            String normalizedEmail = request.email().strip().toLowerCase();
            if (studentRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
                throw new DuplicateResourceException("Email already belongs to another student: " + normalizedEmail);
            }
        }

        studentMapper.applyPatch(existing, request);
        Student saved = studentRepository.save(existing);
        return studentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student existing = findEntityById(id);
        studentRepository.delete(existing);
    }

    private Student findEntityById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    private String normalizeBlankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.strip();
    }
}
