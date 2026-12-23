package com.rafalcaban.simpleshifts.dto;

import com.rafalcaban.simpleshifts.validation.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Data needed to create or update an employee.
 *
 * @param firstName   first name, must not be blank
 * @param lastName    last name, must not be blank
 * @param displayName optional display name, built from the first and last name if not provided
 */
public record EmployeeRequest(
        @NotBlank(message = ValidationMessages.FIRST_NAME_BLANK)
        @Schema(description = "Employee first name", example = "Jan")
        String firstName,

        @NotBlank(message = ValidationMessages.LAST_NAME_BLANK)
        @Schema(description = "Employee last name", example = "Nowak")
        String lastName,

        @Pattern(regexp = ".*\\S.*", message = ValidationMessages.DISPLAY_NAME_BLANK)
        @Schema(description = "Employee display name", example = "Jan Nowak", nullable = true)
        String displayName
) {
}
