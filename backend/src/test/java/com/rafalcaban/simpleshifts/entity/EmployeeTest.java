package com.rafalcaban.simpleshifts.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmployeeTest {

    @Test
    void shouldBuildDisplayNameFromFirstAndLastName() {
        Employee employee = new Employee("Jan", "Kowalski");

        assertThat(employee.getDisplayName()).isEqualTo("Jan Kowalski");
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
}
