package com.rafalcaban.simpleshifts.repository;

import com.rafalcaban.simpleshifts.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Returns all employees except the anonymized ones.
     */
    List<Employee> findAllByAnonymizedAtIsNull();

    /**
     * Returns the employee with the given id, empty if they do not exist or were anonymized.
     */
    Optional<Employee> findByIdAndAnonymizedAtIsNull(Long id);
}
