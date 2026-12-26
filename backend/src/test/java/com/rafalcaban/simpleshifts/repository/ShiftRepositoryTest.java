package com.rafalcaban.simpleshifts.repository;

import com.rafalcaban.simpleshifts.entity.Employee;
import com.rafalcaban.simpleshifts.entity.Shift;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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

    @Test
    void shouldFindOverlapWhenNewShiftIsInsideExistingOne() {
        Employee jan = entityManager.persist(new Employee("Jan", "Kowalski"));
        entityManager.persist(new Shift(jan, STARTS_AT, ENDS_AT));

        LocalDateTime startsAt = LocalDateTime.of(2026, 1, 15, 10, 0);
        LocalDateTime endsAt = LocalDateTime.of(2026, 1, 15, 12, 0);

        assertThat(shiftRepository.existsOverlappingShift(jan.getId(), startsAt, endsAt))
                .isTrue();
    }

    @Test
    void shouldNotFindOverlapWhenNewShiftEndsAtExistingShiftStart() {
        Employee jan = entityManager.persist(new Employee("Jan", "Kowalski"));
        entityManager.persist(new Shift(jan, STARTS_AT, ENDS_AT));

        LocalDateTime startsAt = LocalDateTime.of(2026, 1, 15, 6, 0);
        LocalDateTime endsAt = LocalDateTime.of(2026, 1, 15, 8, 0);

        assertThat(shiftRepository.existsOverlappingShift(jan.getId(), startsAt, endsAt))
                .isFalse();
    }

    @ParameterizedTest
    @CsvSource({
            "6, 10, true",
            "14, 20, true",
            "6, 18, true",
            "16, 22, false"
    })
    void shouldCheckOverlapForDifferentHours(int startHour, int endHour, boolean expected) {
        Employee jan = entityManager.persist(new Employee("Jan", "Kowalski"));
        entityManager.persist(new Shift(jan, STARTS_AT, ENDS_AT));

        LocalDateTime startsAt = LocalDateTime.of(2026, 1, 15, startHour, 0);
        LocalDateTime endsAt = LocalDateTime.of(2026, 1, 15, endHour, 0);

        assertThat(shiftRepository.existsOverlappingShift(jan.getId(), startsAt, endsAt))
                .isEqualTo(expected);
    }

    @Test
    void shouldNotFindOverlapWhenShiftHasSameDateWithDifferentEmployees() {
        Employee jan = entityManager.persist(new Employee("Jan", "Kowalski"));
        Employee anna = entityManager.persist(new Employee("Anna", "Kowalska"));
        entityManager.persist(new Shift(jan, STARTS_AT, ENDS_AT));

        assertThat(shiftRepository.existsOverlappingShift(anna.getId(), STARTS_AT, ENDS_AT))
                .isFalse();
    }

    @Test
    void shouldAllowUpdateWhenNewTimeOverlapsOnlyTheSameShift() {
        Employee jan = entityManager.persist(new Employee("Jan", "Kowalski"));
        Shift shift = entityManager.persist(new Shift(jan, STARTS_AT, ENDS_AT));

        assertThat(shiftRepository.canUpdateShift(
                shift.getId(), jan.getId(), STARTS_AT.plusHours(1), ENDS_AT.plusHours(1)))
                .isTrue();
    }

    @Test
    void shouldNotAllowUpdateWhenNewTimeOverlapsAnotherShift() {
        Employee jan = entityManager.persist(new Employee("Jan", "Kowalski"));
        Shift shift = entityManager.persist(new Shift(jan, STARTS_AT, ENDS_AT));
        entityManager.persist(new Shift(jan, STARTS_AT.plusDays(1), ENDS_AT.plusDays(1)));

        assertThat(shiftRepository.canUpdateShift(
                shift.getId(), jan.getId(), STARTS_AT.plusDays(1), ENDS_AT.plusDays(1)))
                .isFalse();
    }
}
