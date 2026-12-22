package com.ticketanalyzer.dto;

import com.ticketanalyzer.enums.Priority;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public record AnalysisResponse(
        Long id,
        Long ticketId,
        @NotBlank String category,
        @NotNull Priority suggestedPriority,
        @NotNull Priority calculatedPriority,
        @NotNull @Min(0) @Max(100) Integer confidencePercentage,
        @NotBlank String summary,
        @NotEmpty @Valid List<RootCauseResponse> probableRootCauses,
        @NotEmpty List<@NotBlank String> recommendedActions,
        String providerUsed,
        String modelUsed,
        boolean saved,
        String analyzedBy,
        Instant analyzedAt
) {
}
