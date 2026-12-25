package com.rafalcaban.simpleshifts.mapper;

import com.rafalcaban.simpleshifts.dto.ShiftRequest;
import com.rafalcaban.simpleshifts.dto.ShiftResponse;
import com.rafalcaban.simpleshifts.entity.Employee;
import com.rafalcaban.simpleshifts.entity.Shift;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShiftMapperTest {

    private static final long EMPLOYEE_ID = 1000L;
    private static final long OTHER_EMPLOYEE_ID = 2000L;
    private static final LocalDateTime STARTS_AT = LocalDateTime.of(2026, 1, 15, 8, 0);
    private static final LocalDateTime ENDS_AT = LocalDateTime.of(2026, 1, 15, 16, 0);

    private final ShiftMapper mapper = new ShiftMapper();
    private final Employee employee = new Employee("Jan", "Kowalski");

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(employee, "id", EMPLOYEE_ID);
    }

    @Test
    void shouldMapAllFieldsToEntity() {
        ShiftRequest request = new ShiftRequest(EMPLOYEE_ID, STARTS_AT, ENDS_AT);

        Shift shift = mapper.toEntity(request, employee);

        assertThat(shift.getEmployee()).isEqualTo(employee);
        assertThat(shift.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(shift.getEndsAt()).isEqualTo(ENDS_AT);
    }

    @Test
    void shouldThrowWhenEmployeeIdDoesNotMatchRequest() {
        ShiftRequest request = new ShiftRequest(OTHER_EMPLOYEE_ID, STARTS_AT, ENDS_AT);

        assertThatThrownBy(() -> mapper.toEntity(request, employee))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Employee id does not match the request");
    }

    @Test
    void shouldMapAllFieldsToResponse() {
        Instant createdAt = Instant.parse("2026-01-10T10:00:00Z");
        Shift shift = new Shift(employee, STARTS_AT, ENDS_AT);
        ReflectionTestUtils.setField(shift, "id", 1L);
        ReflectionTestUtils.setField(shift, "createdAt", createdAt);

        ShiftResponse response = mapper.toResponse(shift);

        assertThat(response)
                .isEqualTo(new ShiftResponse(1L, EMPLOYEE_ID, STARTS_AT, ENDS_AT, createdAt));
    }
}
