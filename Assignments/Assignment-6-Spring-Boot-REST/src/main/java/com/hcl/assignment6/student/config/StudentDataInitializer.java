package com.hcl.assignment6.student.config;

import com.hcl.assignment6.student.entity.Student;
import com.hcl.assignment6.student.entity.StudentStatus;
import com.hcl.assignment6.student.repository.StudentRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Populates sample student records on startup when the database is empty.
 */
@Component
public class StudentDataInitializer implements ApplicationRunner {

    private final StudentRepository studentRepository;

    public StudentDataInitializer(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (studentRepository.count() > 0) {
            return;
        }
        studentRepository.saveAll(List.of(
                new Student("STU-001", "Aarav Sharma", "aarav.sharma@hcl.edu", "Computer Science", 2024, 92, StudentStatus.ACTIVE),
                new Student("STU-002", "Diya Nair", "diya.nair@hcl.edu", "Information Tech", 2024, 86, StudentStatus.ACTIVE),
                new Student("STU-003", "Karthik Rajan", "karthik.rajan@hcl.edu", "Computer Science", 2023, 74, StudentStatus.ACTIVE),
                new Student("STU-004", "Meera Krishnan", "meera.krishnan@hcl.edu", "Data Science", 2023, 95, StudentStatus.GRADUATED),
                new Student("STU-005", "Rohan Verma", "rohan.verma@hcl.edu", "Electronics", 2023, 58, StudentStatus.PROBATION)
        ));
    }
}
