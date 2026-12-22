package com.ticketanalyzer.dto;

import jakarta.validation.constraints.NotBlank;

public record RootCauseResponse(
        @NotBlank String cause,
        @NotBlank String likelihood,
        String explanation
) {
}
