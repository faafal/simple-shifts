package com.rafalcaban.simpleshifts.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record EmployeeResponse(
        @Schema(description = "Employee id", example = "7", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,
        @Schema(description = "Employee first name", example = "Jan")
        String firstName,
        @Schema(description = "Employee last name", example = "Nowak")
        String lastName,
        @Schema(description = "Employee display name", example = "Jan Nowak")
        String displayName,
        @Schema(description = "Employee creation date", example = "2026-01-15T10:00:00Z", accessMode = Schema.AccessMode.READ_ONLY)
        Instant createdAt
) {
}
