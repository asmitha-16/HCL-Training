package com.hcl.assignment6.student.service;

import com.hcl.assignment6.student.dto.CreateStudentRequest;
import com.hcl.assignment6.student.dto.PatchStudentRequest;
import com.hcl.assignment6.student.dto.StudentMapper;
import com.hcl.assignment6.student.dto.StudentResponse;
import com.hcl.assignment6.student.entity.Student;
import com.hcl.assignment6.student.entity.StudentStatus;
import com.hcl.assignment6.student.exception.DuplicateResourceException;
import com.hcl.assignment6.student.exception.InvalidPatchRequestException;
import com.hcl.assignment6.student.exception.ResourceNotFoundException;
import com.hcl.assignment6.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentServiceImpl studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentServiceImpl(studentRepository, new StudentMapper());
    }

    @Test
    void createStudent_normalizesFieldsAndComputesGrade() {
        CreateStudentRequest request = new CreateStudentRequest(
                " stu-201 ",
                "  Ananya Rao  ",
                "  ANANYA.RAO@HCL.EDU ",
                " Computer Science ",
                2025,
                91,
                null
        );

        when(studentRepository.existsByStudentCodeIgnoreCase("STU-201")).thenReturn(false);
        when(studentRepository.existsByEmailIgnoreCase("ananya.rao@hcl.edu")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student entity = invocation.getArgument(0);
            entity.setId(10L);
            return entity;
        });

        StudentResponse response = studentService.createStudent(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.studentCode()).isEqualTo("STU-201");
        assertThat(response.fullName()).isEqualTo("Ananya Rao");
        assertThat(response.email()).isEqualTo("ananya.rao@hcl.edu");
        assertThat(response.grade()).isEqualTo("A+");
        assertThat(response.status()).isEqualTo(StudentStatus.ACTIVE);
    }

    @Test
    void createStudent_throwsConflictWhenCodeExists() {
        CreateStudentRequest request = new CreateStudentRequest(
                "STU-001", "Test Student", "test@hcl.edu", "IT", 2024, 80, StudentStatus.ACTIVE);
        when(studentRepository.existsByStudentCodeIgnoreCase("STU-001")).thenReturn(true);

        assertThatThrownBy(() -> studentService.createStudent(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("STU-001");
    }

    @Test
    void patchStudent_throwsWhenNoFieldsProvided() {
        PatchStudentRequest emptyPatch = new PatchStudentRequest(null, null, null, null, null, null);

        assertThatThrownBy(() -> studentService.patchStudent(1L, emptyPatch))
                .isInstanceOf(InvalidPatchRequestException.class);
    }

    @Test
    void getStudentById_throwsNotFoundWhenMissing() {
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void deleteStudent_deletesExistingEntity() {
        Student existing = new Student("STU-010", "Vikram Das", "vikram@hcl.edu", "ECE", 2024, 78, StudentStatus.ACTIVE);
        existing.setId(5L);
        when(studentRepository.findById(5L)).thenReturn(Optional.of(existing));

        studentService.deleteStudent(5L);

        verify(studentRepository).delete(existing);
    }
}
