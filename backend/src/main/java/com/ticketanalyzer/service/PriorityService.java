package com.ticketanalyzer.service;

import com.ticketanalyzer.enums.Impact;
import com.ticketanalyzer.enums.Priority;
import com.ticketanalyzer.enums.Urgency;
import org.springframework.stereotype.Service;

/**
 * Deterministic priority calculator implementing the mandatory Impact x Urgency matrix:
 *
 * Impact \ Urgency | Low | Medium | High | Critical
 * Individual user  | P4  | P3     | P2   | P1
 * Multiple users   | P3  | P3     | P2   | P1
 * Department       | P3  | P2     | P1   | P1
 * Enterprise-wide  | P2  | P1     | P1   | P1
 */
@Service
public class PriorityService {

    public Priority calculatePriority(Impact impact, Urgency urgency) {
        if (impact == null || urgency == null) {
            throw new IllegalArgumentException("Impact and urgency are required to calculate priority.");
        }

        return switch (impact) {
            case INDIVIDUAL_USER -> switch (urgency) {
                case LOW -> Priority.P4;
                case MEDIUM -> Priority.P3;
                case HIGH -> Priority.P2;
                case CRITICAL -> Priority.P1;
            };
            case MULTIPLE_USERS -> switch (urgency) {
                case LOW -> Priority.P3;
                case MEDIUM -> Priority.P3;
                case HIGH -> Priority.P2;
                case CRITICAL -> Priority.P1;
            };
            case DEPARTMENT -> switch (urgency) {
                case LOW -> Priority.P3;
                case MEDIUM -> Priority.P2;
                case HIGH -> Priority.P1;
                case CRITICAL -> Priority.P1;
            };
            case ENTERPRISE_WIDE -> switch (urgency) {
                case LOW -> Priority.P2;
                case MEDIUM -> Priority.P1;
                case HIGH -> Priority.P1;
                case CRITICAL -> Priority.P1;
            };
        };
    }
}
