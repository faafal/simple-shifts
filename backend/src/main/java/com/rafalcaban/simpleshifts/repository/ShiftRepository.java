package com.rafalcaban.simpleshifts.repository;

import com.rafalcaban.simpleshifts.entity.Shift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Long> {

    List<Shift> findByEmployeeId(Long employeeId);

}
