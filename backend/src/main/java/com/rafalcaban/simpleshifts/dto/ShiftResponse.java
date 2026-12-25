package com.rafalcaban.simpleshifts.dto;

import java.time.Instant;
import java.time.LocalDateTime;

public record ShiftResponse(
        Long id,
        Long employeeId,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        Instant createdAt
) {
}
