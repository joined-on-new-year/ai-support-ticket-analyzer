package com.ticketanalyzer.dto;

import com.ticketanalyzer.enums.Impact;
import com.ticketanalyzer.enums.Urgency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AnalysisRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 5000, message = "Description must be at most 5000 characters")
        String description,

        @NotBlank(message = "Service/category is required")
        @Size(max = 100, message = "Service/category must be at most 100 characters")
        String serviceCategory,

        @NotNull(message = "Impact is required")
        Impact impact,

        @NotNull(message = "Urgency is required")
        Urgency urgency,

        @Size(max = 3000, message = "Error message must be at most 3000 characters")
        String errorMessage
) {
}
