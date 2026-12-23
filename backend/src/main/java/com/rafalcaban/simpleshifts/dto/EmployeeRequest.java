package com.rafalcaban.simpleshifts.dto;

import com.rafalcaban.simpleshifts.validation.ValidationMessages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EmployeeRequest(
        @NotBlank(message = ValidationMessages.FIRST_NAME_BLANK)
        String firstName,

        @NotBlank(message = ValidationMessages.LAST_NAME_BLANK)
        String lastName,

        @Pattern(regexp = ".*\\S.*", message = ValidationMessages.DISPLAY_NAME_BLANK)
        String displayName
) {
}
