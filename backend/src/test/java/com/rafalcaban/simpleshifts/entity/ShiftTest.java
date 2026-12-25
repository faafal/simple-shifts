package com.rafalcaban.simpleshifts.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShiftTest {

    private static final LocalDateTime STARTS_AT = LocalDateTime.of(2026, 1, 15, 8, 0);
    private static final LocalDateTime ENDS_AT = LocalDateTime.of(2026, 1, 15, 16, 0);

    private final Employee employee = new Employee("Jan", "Kowalski");

    @Test
    void shouldThrowWhenEmployeeIsNull() {
        assertThatThrownBy(() -> new Shift(null, STARTS_AT, ENDS_AT))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Employee must not be null");
    }

    @Test
    void shouldThrowWhenStartsAtIsNull() {
        assertThatThrownBy(() -> new Shift(employee, null, ENDS_AT))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Start time must not be null");
    }

    @Test
    void shouldThrowWhenEndsAtIsNull() {
        assertThatThrownBy(() -> new Shift(employee, STARTS_AT, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("End time must not be null");
    }

    @Test
    void shouldThrowWhenShiftEndsBeforeItStarts() {
        LocalDateTime startsAt = LocalDateTime.of(2026, 1, 15, 16, 0);
        LocalDateTime endsAt = startsAt.minusHours(8);

        assertThatThrownBy(() -> new Shift(employee, startsAt, endsAt))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End time must be after start time");
    }

    @Test
    void shouldThrowWhenShiftEndsWhenItStarts() {
        LocalDateTime startsAt = LocalDateTime.of(2026, 1, 15, 16, 0);

        assertThatThrownBy(() -> new Shift(employee, startsAt, startsAt))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End time must be after start time");
    }

    @Test
    void shouldCreateShift() {
        Shift shift = new Shift(employee, STARTS_AT, ENDS_AT);

        assertThat(shift.getEmployee()).isEqualTo(employee);
        assertThat(shift.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(shift.getEndsAt()).isEqualTo(ENDS_AT);
    }

    @Test
    void shouldUpdateShift() {
        Shift shift = new Shift(employee, STARTS_AT, ENDS_AT);
        Employee newEmployee = new Employee("Anna", "Nowak");

        shift.update(newEmployee, STARTS_AT.plusDays(1), ENDS_AT.plusDays(1));

        assertThat(shift.getEmployee()).isEqualTo(newEmployee);
        assertThat(shift.getStartsAt()).isEqualTo(STARTS_AT.plusDays(1));
        assertThat(shift.getEndsAt()).isEqualTo(ENDS_AT.plusDays(1));
    }

    @Test
    void shouldNotChangeShiftWhenUpdateIsInvalid() {
        Shift shift = new Shift(employee, STARTS_AT, ENDS_AT);
        Employee newEmployee = new Employee("Anna", "Nowak");

        assertThatThrownBy(() -> shift.update(newEmployee, ENDS_AT, STARTS_AT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End time must be after start time");

        assertThat(shift.getEmployee()).isEqualTo(employee);
        assertThat(shift.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(shift.getEndsAt()).isEqualTo(ENDS_AT);
    }
}
