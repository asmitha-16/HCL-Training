package com.hcl.assignment4;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudentGradeCalculatorTest {

    @Test
    void normalizeStudentName_collapsesExtraWhitespace() {
        assertEquals("Asmitha B", StudentGradeCalculator.normalizeStudentName("   Asmitha   B   "));
    }

    @Test
    void normalizeStudentName_throwsOnBlankInput() {
        assertThrows(IllegalArgumentException.class,
                () -> StudentGradeCalculator.normalizeStudentName("   "));
    }

    @Test
    void calculateAverageMarks_preservesFractionalMean() {
        // Verifies the integer-division defect (175 / 2 -> 87.0 instead of 87.5) is fixed.
        double average = StudentGradeCalculator.calculateAverageMarks(List.of(85, 90));
        assertEquals(87.5, average, 0.0001);
    }

    @Test
    void calculateAverageMarks_throwsOnEmptyList() {
        assertThrows(IllegalArgumentException.class,
                () -> StudentGradeCalculator.calculateAverageMarks(List.of()));
    }
}
