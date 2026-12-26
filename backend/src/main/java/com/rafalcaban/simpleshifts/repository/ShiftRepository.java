package com.rafalcaban.simpleshifts.repository;

import com.rafalcaban.simpleshifts.entity.Shift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Long> {

    List<Shift> findByEmployeeId(Long employeeId);

    /**
     * Checks whether the employee already has a shift that overlaps the given time range.
     * Shifts that only touch, such as 8:00-16:00 and 16:00-22:00, do not overlap.
     *
     * @param employeeId id of the employee
     * @param startsAt   start of the checked time range
     * @param endsAt     end of the checked time range
     * @return true if there is at least one overlapping shift
     */
    @Query("""
            SELECT COUNT(s) > 0
            FROM Shift s
            WHERE s.employee.id = :employeeId
              AND s.startsAt < :endsAt
              AND s.endsAt > :startsAt
            """)
    boolean existsOverlappingShift(Long employeeId, LocalDateTime startsAt, LocalDateTime endsAt);
}
