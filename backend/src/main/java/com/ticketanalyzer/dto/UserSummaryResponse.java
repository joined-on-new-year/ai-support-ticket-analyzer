package com.ticketanalyzer.dto;

import com.ticketanalyzer.enums.Role;

public record UserSummaryResponse(
        Long id,
        String username,
        String fullName,
        String email,
        Role role
) {
}
