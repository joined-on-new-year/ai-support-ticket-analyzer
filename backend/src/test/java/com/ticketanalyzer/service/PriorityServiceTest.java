package com.ticketanalyzer.service;

import com.ticketanalyzer.enums.Impact;
import com.ticketanalyzer.enums.Priority;
import com.ticketanalyzer.enums.Urgency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PriorityServiceTest {

    private final PriorityService priorityService = new PriorityService();

    @ParameterizedTest
    @CsvSource({
            "INDIVIDUAL_USER, LOW, P4",
            "INDIVIDUAL_USER, MEDIUM, P3",
            "INDIVIDUAL_USER, HIGH, P2",
            "INDIVIDUAL_USER, CRITICAL, P1",
            "MULTIPLE_USERS, LOW, P3",
            "MULTIPLE_USERS, MEDIUM, P3",
            "MULTIPLE_USERS, HIGH, P2",
            "MULTIPLE_USERS, CRITICAL, P1",
            "DEPARTMENT, LOW, P3",
            "DEPARTMENT, MEDIUM, P2",
            "DEPARTMENT, HIGH, P1",
            "DEPARTMENT, CRITICAL, P1",
            "ENTERPRISE_WIDE, LOW, P2",
            "ENTERPRISE_WIDE, MEDIUM, P1",
            "ENTERPRISE_WIDE, HIGH, P1",
            "ENTERPRISE_WIDE, CRITICAL, P1"
    })
    void calculatesEveryCellOfMandatoryMatrix(Impact impact, Urgency urgency, Priority expected) {
        assertEquals(expected, priorityService.calculatePriority(impact, urgency));
    }

    @Test
    void rejectsNullInputs() {
        assertThrows(IllegalArgumentException.class, () -> priorityService.calculatePriority(null, Urgency.HIGH));
        assertThrows(IllegalArgumentException.class, () -> priorityService.calculatePriority(Impact.DEPARTMENT, null));
    }
}
