package com.rafalcaban.simpleshifts.dto;

import java.time.Instant;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String displayName,
        Instant createdAt
) {
}
