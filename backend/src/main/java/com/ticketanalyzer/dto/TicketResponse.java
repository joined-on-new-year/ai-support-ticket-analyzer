package com.ticketanalyzer.dto;

import com.ticketanalyzer.enums.Impact;
import com.ticketanalyzer.enums.Priority;
import com.ticketanalyzer.enums.TicketStatus;
import com.ticketanalyzer.enums.Urgency;

import java.time.Instant;

public record TicketResponse(
        Long id,
        String ticketKey,
        String title,
        String description,
        String serviceCategory,
        Impact impact,
        Urgency urgency,
        Priority priority,
        TicketStatus status,
        String errorMessage,
        String assignedToUsername,
        String assignedToFullName,
        boolean hasSavedAnalysis,
        Instant createdAt,
        Instant updatedAt
) {
}
