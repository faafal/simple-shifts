package com.rafalcaban.simpleshifts.repository;

import com.rafalcaban.simpleshifts.entity.Employee;
import com.rafalcaban.simpleshifts.entity.Shift;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ShiftRepositoryTest {

    private static final LocalDateTime STARTS_AT = LocalDateTime.of(2026, 1, 15, 8, 0);
    private static final LocalDateTime ENDS_AT = LocalDateTime.of(2026, 1, 15, 16, 0);

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ShiftRepository shiftRepository;

    @Test
    void shouldFindOnlyShiftsOfGivenEmployee() {
        Employee jan = entityManager.persist(new Employee("Jan", "Kowalski"));
        Employee anna = entityManager.persist(new Employee("Anna", "Nowak"));

        Shift janFirstShift = entityManager.persist(new Shift(jan, STARTS_AT, ENDS_AT));
        Shift janSecondShift = entityManager.persist(new Shift(jan, STARTS_AT.plusDays(1), ENDS_AT.plusDays(1)));
        entityManager.persist(new Shift(anna, STARTS_AT, ENDS_AT));

        List<Shift> shifts = shiftRepository.findByEmployeeId(jan.getId());

        assertThat(shifts).containsExactlyInAnyOrder(janFirstShift, janSecondShift);
    }
}
