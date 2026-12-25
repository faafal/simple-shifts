package com.rafalcaban.simpleshifts.dto;

import com.rafalcaban.simpleshifts.validation.ValidTimeRange;
import com.rafalcaban.simpleshifts.validation.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Data needed to create or update a shift.
 *
 * @param employeeId id of the employee who works the shift, must not be null
 * @param startsAt   start time, must not be null
 * @param endsAt     end time, must not be null and must be after the start time
 */
@ValidTimeRange
public record ShiftRequest(
        @NotNull(message = ValidationMessages.EMPLOYEE_ID_NULL)
        @Schema(description = "Id of the employee who works the shift", example = "7")
        Long employeeId,

        @NotNull(message = ValidationMessages.STARTS_AT_NULL)
        @Schema(description = "Shift start time", example = "2026-01-15T08:00:00")
        LocalDateTime startsAt,

        @NotNull(message = ValidationMessages.ENDS_AT_NULL)
        @Schema(description = "Shift end time, must be after the start time", example = "2026-01-15T16:00:00")
        LocalDateTime endsAt
) {
}
