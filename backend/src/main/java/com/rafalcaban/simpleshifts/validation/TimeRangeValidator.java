package com.rafalcaban.simpleshifts.validation;

import com.rafalcaban.simpleshifts.dto.ShiftRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TimeRangeValidator implements ConstraintValidator<ValidTimeRange, ShiftRequest> {

    @Override
    public boolean isValid(ShiftRequest request, ConstraintValidatorContext context) {
        if (request.startsAt() == null || request.endsAt() == null) {
            return true;
        }
        if (request.startsAt().isBefore(request.endsAt())) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("endsAt")
                .addConstraintViolation();
        return false;
    }
}
