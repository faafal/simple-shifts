package com.rafalcaban.simpleshifts.repository;

import com.rafalcaban.simpleshifts.entity.Employee;
import com.rafalcaban.simpleshifts.entity.Shift;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EmployeeRepositoryTest {

    private static final Instant ANONYMIZED_AT = Instant.parse("2026-03-01T12:00:00Z");
    private static final LocalDateTime STARTS_AT = LocalDateTime.of(2026, 1, 15, 8, 0);
    private static final LocalDateTime ENDS_AT = LocalDateTime.of(2026, 1, 15, 16, 0);

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void shouldReturnActiveAndInactiveEmployeesWithoutAnonymizedOnes() {
        Employee active = entityManager.persist(new Employee("Jan", "Kowalski"));
        Employee inactive = new Employee("Anna", "Nowak");
        inactive.deactivate();
        entityManager.persist(inactive);
        persistAnonymizedEmployee();

        assertThat(employeeRepository.findAllByAnonymizedAtIsNull())
                .containsExactlyInAnyOrder(active, inactive);
    }

    @Test
    void shouldFindEmployeeThatIsNotAnonymized() {
        Employee employee = entityManager.persist(new Employee("Jan", "Kowalski"));

        assertThat(employeeRepository.findByIdAndAnonymizedAtIsNull(employee.getId()))
                .contains(employee);
    }

    @Test
    void shouldNotFindAnonymizedEmployee() {
        Employee anonymized = persistAnonymizedEmployee();

        assertThat(employeeRepository.findByIdAndAnonymizedAtIsNull(anonymized.getId()))
                .isEmpty();
    }

    @Test
    void shouldKeepShiftsOfAnonymizedEmployee() {
        Employee employee = entityManager.persist(new Employee("Jan", "Kowalski"));
        Shift shift = entityManager.persist(new Shift(employee, STARTS_AT, ENDS_AT));

        employee.anonymize(ANONYMIZED_AT);
        entityManager.flush();
        entityManager.clear();

        Shift found = entityManager.find(Shift.class, shift.getId());
        assertThat(found.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(found.getEndsAt()).isEqualTo(ENDS_AT);
        assertThat(found.getEmployee().getId()).isEqualTo(employee.getId());
        assertThat(found.getEmployee().getDisplayName()).isEqualTo("Deleted employee");
    }

    private Employee persistAnonymizedEmployee() {
        Employee employee = new Employee("Piotr", "Wiśniewski");
        employee.anonymize(ANONYMIZED_AT);
        return entityManager.persist(employee);
    }
}
