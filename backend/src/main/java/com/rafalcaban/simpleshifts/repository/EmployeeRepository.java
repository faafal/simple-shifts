package com.rafalcaban.simpleshifts.repository;

import com.rafalcaban.simpleshifts.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
