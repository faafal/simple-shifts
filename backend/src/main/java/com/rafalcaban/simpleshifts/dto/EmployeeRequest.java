package com.rafalcaban.simpleshifts.dto;

public record EmployeeRequest(
        String firstName,
        String lastName,
        String displayName
) {
}
