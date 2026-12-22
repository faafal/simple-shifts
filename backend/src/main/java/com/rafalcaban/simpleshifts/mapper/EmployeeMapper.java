package com.rafalcaban.simpleshifts.mapper;

import com.rafalcaban.simpleshifts.dto.EmployeeRequest;
import com.rafalcaban.simpleshifts.dto.EmployeeResponse;
import com.rafalcaban.simpleshifts.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeRequest request) {
        if (request.displayName() == null) {
            return new Employee(request.firstName(), request.lastName());
        }
        return new Employee(request.firstName(), request.lastName(), request.displayName());
    }

    public EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getDisplayName(),
                employee.getCreatedAt()
        );
    }
}
