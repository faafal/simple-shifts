package com.rafalcaban.simpleshifts.dto;

import com.rafalcaban.simpleshifts.validation.ValidTimeRange;
import com.rafalcaban.simpleshifts.validation.ValidationMessages;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@ValidTimeRange
public record ShiftRequest(
        @NotNull(message = ValidationMessages.EMPLOYEE_ID_NULL)
        Long employeeId,

        @NotNull(message = ValidationMessages.STARTS_AT_NULL)
        LocalDateTime startsAt,

        @NotNull(message = ValidationMessages.ENDS_AT_NULL)
        LocalDateTime endsAt
) {
}
