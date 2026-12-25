package com.rafalcaban.simpleshifts.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * Shift data returned by the API.
 *
 * @param id         id assigned by the database
 * @param employeeId id of the employee who works the shift
 * @param startsAt   start time
 * @param endsAt     end time, always after the start time
 * @param createdAt  moment the shift was created, never changes
 */
public record ShiftResponse(
        @Schema(description = "Shift id", example = "10", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,
        @Schema(description = "Id of the employee who works the shift", example = "7")
        Long employeeId,
        @Schema(description = "Shift start time", example = "2026-01-15T08:00:00")
        LocalDateTime startsAt,
        @Schema(description = "Shift end time", example = "2026-01-15T16:00:00")
        LocalDateTime endsAt,
        @Schema(description = "Shift creation date", example = "2026-01-10T10:00:00Z", accessMode = Schema.AccessMode.READ_ONLY)
        Instant createdAt
) {
}
