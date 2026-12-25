package com.rafalcaban.simpleshifts.validation;

import com.rafalcaban.simpleshifts.dto.ShiftRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TimeRangeValidatorTest {

    private static final LocalDateTime STARTS_AT = LocalDateTime.of(2026, 1, 15, 8, 0);
    private static final LocalDateTime ENDS_AT = LocalDateTime.of(2026, 1, 15, 16, 0);

    @Test
    void shouldAcceptEndAfterStart() {
        assertThat(validate(new ShiftRequest(1L, STARTS_AT, ENDS_AT))).isEmpty();
    }

    @Test
    void shouldRejectEndBeforeStart() {
        assertInvalidTimeRange(validate(new ShiftRequest(1L, ENDS_AT, STARTS_AT)));
    }

    @Test
    void shouldRejectEndEqualToStart() {
        assertInvalidTimeRange(validate(new ShiftRequest(1L, STARTS_AT, STARTS_AT)));
    }

    @Test
    void shouldReportOnlyMissingDateWhenEndIsNull() {
        assertThat(validate(new ShiftRequest(1L, STARTS_AT, null)))
                .extracting(ConstraintViolation::getMessage)
                .containsExactly("End time must not be null");
    }

    private Set<ConstraintViolation<ShiftRequest>> validate(ShiftRequest request) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            return factory.getValidator().validate(request);
        }
    }

    private void assertInvalidTimeRange(Set<ConstraintViolation<ShiftRequest>> violations) {
        assertThat(violations).singleElement().satisfies(violation -> {
            assertThat(violation.getPropertyPath()).hasToString("endsAt");
            assertThat(violation.getMessage()).isEqualTo("End time must be after start time");
        });
    }
}
