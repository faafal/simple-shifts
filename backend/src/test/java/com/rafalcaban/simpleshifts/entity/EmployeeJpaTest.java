package com.rafalcaban.simpleshifts.entity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EmployeeJpaTest {

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSetCreatedAtOnSave() {
        Employee employee = new Employee("Jan", "Kowalski");
        assertThat(employee.getCreatedAt()).isNull();

        Instant before = Instant.now().truncatedTo(ChronoUnit.MICROS);
        entityManager.persistAndFlush(employee);
        Instant after = Instant.now();

        entityManager.clear();
        Employee found = entityManager.find(Employee.class, employee.getId());

        assertThat(found.getCreatedAt()).isBetween(before, after);
    }

    @Test
    void shouldNotUpdateCreatedAt() {
        Employee employee = entityManager.persistAndFlush(new Employee("Jan", "Kowalski"));
        entityManager.clear();

        Employee saved = entityManager.find(Employee.class, employee.getId());
        Instant originalDate = saved.getCreatedAt();
        Instant changedDate = originalDate.plus(1, ChronoUnit.DAYS);

        ReflectionTestUtils.setField(saved, "createdAt", changedDate);
        entityManager.flush();
        entityManager.clear();

        Employee found = entityManager.find(Employee.class, employee.getId());

        assertThat(found.getCreatedAt()).isEqualTo(originalDate);
    }
}
