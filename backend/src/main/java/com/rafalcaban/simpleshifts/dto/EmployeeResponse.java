package com.rafalcaban.simpleshifts.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * Employee data returned by the API.
 *
 * @param id          id assigned by the database
 * @param firstName   first name
 * @param lastName    last name
 * @param displayName name shown to users, always present
 * @param active      whether the employee is active
 * @param createdAt   moment the employee was created, never changes
 */
public record EmployeeResponse(
        @Schema(description = "Employee id", example = "7", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,
        @Schema(description = "Employee first name", example = "Jan")
        String firstName,
        @Schema(description = "Employee last name", example = "Nowak")
        String lastName,
        @Schema(description = "Employee display name", example = "Jan Nowak")
        String displayName,
        @Schema(description = "Whether the employee is active", example = "true")
        boolean active,
        @Schema(description = "Employee creation date", example = "2026-01-15T10:00:00Z", accessMode = Schema.AccessMode.READ_ONLY)
        Instant createdAt
) {
}
