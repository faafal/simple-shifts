package com.rafalcaban.simpleshifts.mapper;

import com.rafalcaban.simpleshifts.dto.EmployeeRequest;
import com.rafalcaban.simpleshifts.dto.EmployeeResponse;
import com.rafalcaban.simpleshifts.entity.Employee;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmployeeMapperTest {

    private final EmployeeMapper mapper = new EmployeeMapper();

    @Test
    void shouldBuildDisplayNameWhenNotProvided() {
        Employee employee = mapper.toEntity(new EmployeeRequest("Jan", "Kowalski", null));

        assertThat(employee.getDisplayName()).isEqualTo("Jan Kowalski");
    }

    @Test
    void shouldKeepProvidedDisplayName() {
        Employee employee = mapper.toEntity(new EmployeeRequest("Jan", "Kowalski", "Janek"));

        assertThat(employee.getFirstName()).isEqualTo("Jan");
        assertThat(employee.getLastName()).isEqualTo("Kowalski");
        assertThat(employee.getDisplayName()).isEqualTo("Janek");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void shouldThrowWhenDisplayNameIsBlank(String displayName) {
        EmployeeRequest request = new EmployeeRequest("Jan", "Kowalski", displayName);

        assertThatThrownBy(() -> mapper.toEntity(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Display name must not be blank");
    }

    @Test
    void shouldMapAllFieldsToResponse() {
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        Employee employee = new Employee("Jan", "Kowalski", "Janek");
        ReflectionTestUtils.setField(employee, "id", 1L);
        ReflectionTestUtils.setField(employee, "createdAt", createdAt);

        EmployeeResponse response = mapper.toResponse(employee);

        assertThat(response)
                .isEqualTo(new EmployeeResponse(1L, "Jan", "Kowalski", "Janek", true, createdAt));
    }
}
