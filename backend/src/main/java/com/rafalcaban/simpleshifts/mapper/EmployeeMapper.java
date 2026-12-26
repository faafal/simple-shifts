package com.rafalcaban.simpleshifts.mapper;

import com.rafalcaban.simpleshifts.dto.EmployeeRequest;
import com.rafalcaban.simpleshifts.dto.EmployeeResponse;
import com.rafalcaban.simpleshifts.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeRequest employeeRequest) {
        if (employeeRequest.displayName() == null) {
            return new Employee(employeeRequest.firstName(), employeeRequest.lastName());
        }
        return new Employee(employeeRequest.firstName(), employeeRequest.lastName(), employeeRequest.displayName());
    }

    public EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getDisplayName(),
                employee.isActive(),
                employee.getCreatedAt()
        );
    }
}
