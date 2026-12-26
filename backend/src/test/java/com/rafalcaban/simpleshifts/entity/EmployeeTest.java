package com.rafalcaban.simpleshifts.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmployeeTest {

    @Test
    void shouldBuildDisplayNameFromFirstAndLastName() {
        Employee employee = new Employee("Jan", "Kowalski");

        assertThat(employee.getDisplayName()).isEqualTo("Jan Kowalski");
    }

    @Test
    void shouldSetActiveToTrueOnCreate() {
        Employee employee = new Employee("Jan", "Kowalski");

        assertThat(employee.isActive()).isTrue();
    }

    @Test
    void shouldKeepProvidedDisplayName() {
        Employee employee = new Employee("Jan", "Kowalski", "Janek");

        assertThat(employee.getDisplayName()).isEqualTo("Janek");
    }

    @Test
    void shouldTrimNames() {
        Employee employee = new Employee("  Jan  ", "  Kowalski  ", "  Janek  ");

        assertThat(employee.getFirstName()).isEqualTo("Jan");
        assertThat(employee.getLastName()).isEqualTo("Kowalski");
        assertThat(employee.getDisplayName()).isEqualTo("Janek");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void shouldThrowWhenFirstNameIsBlank(String firstName) {
        assertThatThrownBy(() -> new Employee(firstName, "Kowalski"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("First name must not be blank");
        assertThatThrownBy(() -> new Employee(firstName, "Kowalski", "Janek"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("First name must not be blank");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void shouldThrowWhenLastNameIsBlank(String lastName) {
        assertThatThrownBy(() -> new Employee("Jan", lastName))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Last name must not be blank");
        assertThatThrownBy(() -> new Employee("Jan", lastName, "Janek"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Last name must not be blank");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void shouldThrowWhenDisplayNameIsBlank(String displayName) {
        assertThatThrownBy(() -> new Employee("Jan", "Kowalski", displayName))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Display name must not be blank");
    }

    @Test
    void shouldUpdateNamesAndKeepIdAndCreatedAt() {
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        Employee employee = new Employee("Jan", "Kowalski", "Janek");
        ReflectionTestUtils.setField(employee, "id", 1L);
        ReflectionTestUtils.setField(employee, "createdAt", createdAt);

        employee.update("Anna", "Nowak", "Ania");

        assertThat(employee.getFirstName()).isEqualTo("Anna");
        assertThat(employee.getLastName()).isEqualTo("Nowak");
        assertThat(employee.getDisplayName()).isEqualTo("Ania");
        assertThat(employee.getId()).isEqualTo(1L);
        assertThat(employee.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void shouldRebuildDisplayNameWhenUpdatedWithoutIt() {
        Employee employee = new Employee("Jan", "Kowalski", "Janek");

        employee.update("Anna", "Nowak", null);

        assertThat(employee.getDisplayName()).isEqualTo("Anna Nowak");
    }

    @ParameterizedTest
    @CsvSource({
            "'', Nowak, Ania, First name must not be blank",
            "'   ', Nowak, Ania, First name must not be blank",
            "Anna, '', Ania, Last name must not be blank",
            "Anna, '   ', Ania, Last name must not be blank",
            "Anna, Nowak, '', Display name must not be blank",
            "Anna, Nowak, '   ', Display name must not be blank"
    })
    void shouldThrowWhenUpdatedWithBlankName(
            String firstName, String lastName, String displayName, String expectedMessage) {
        Employee employee = new Employee("Jan", "Kowalski");

        assertThatThrownBy(() -> employee.update(firstName, lastName, displayName))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    void shouldBeInactiveAfterDeactivation() {
        Employee employee = new Employee("Jan", "Kowalski");

        employee.deactivate();

        assertThat(employee.isActive()).isFalse();
    }

    @Test
    void shouldBeActiveAgainAfterActivation() {
        Employee employee = new Employee("Jan", "Kowalski");
        employee.deactivate();

        employee.activate();

        assertThat(employee.isActive()).isTrue();
    }

    @Test
    void shouldStayInactiveWhenDeactivatedTwice() {
        Employee employee = new Employee("Jan", "Kowalski");
        employee.deactivate();

        employee.deactivate();

        assertThat(employee.isActive()).isFalse();
    }

    @Test
    void shouldStayActiveWhenActivatedWhileActive() {
        Employee employee = new Employee("Jan", "Kowalski");

        employee.activate();

        assertThat(employee.isActive()).isTrue();
    }

    @Test
    void shouldReplacePersonalDataWhenAnonymized() {
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        Instant anonymizedAt = Instant.parse("2026-03-01T12:00:00Z");
        Employee employee = new Employee("Jan", "Kowalski", "Janek");
        ReflectionTestUtils.setField(employee, "id", 1L);
        ReflectionTestUtils.setField(employee, "createdAt", createdAt);

        employee.anonymize(anonymizedAt);

        assertThat(employee.getFirstName()).isEqualTo("Deleted");
        assertThat(employee.getLastName()).isEqualTo("Employee");
        assertThat(employee.getDisplayName()).isEqualTo("Deleted employee");
        assertThat(employee.getAnonymizedAt()).isEqualTo(anonymizedAt);
        assertThat(employee.isActive()).isFalse();
        assertThat(employee.getId()).isEqualTo(1L);
        assertThat(employee.getCreatedAt()).isEqualTo(createdAt);
    }
}
