package com.mock3;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudentMarksServiceTest {

    private final StudentMarksService service = new StudentMarksService();

    @Test
    void normalizeName_trimsAndHandlesBlank() {
        assertEquals("Asha", service.normalizeName("  Asha  "));
        assertEquals("Unknown", service.normalizeName("   "));
        assertEquals("Unknown", service.normalizeName(null));
    }

    @Test
    void countPassed_countsMarksAtLeast50() {
        assertEquals(3, service.countPassed(List.of(42, 50, 81, 49, 90)));
    }

    @Test
    void calculateAverage_returnsExpectedAverage() {
        assertEquals(79.33, service.calculateAverage(List.of(67, 81, 90)), 0.01);
    }

    @Test
    void calculateAverage_rejectsEmptyList() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateAverage(List.of()));
    }

    @Disabled("Lab exercise: remove @Disabled to observe a failing test and debug with a breakpoint")
    @Test
    void debugExercise_intentionalFailureForBreakpointLab() {
        double avg = service.calculateAverage(List.of(80, 90));
        assertEquals(80.0, avg, 0.01); // Intentional bug in expected value (85.0 vs 80.0)
    }
}
