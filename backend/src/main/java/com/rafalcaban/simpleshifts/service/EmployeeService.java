package com.rafalcaban.simpleshifts.service;

import com.rafalcaban.simpleshifts.dto.EmployeeRequest;
import com.rafalcaban.simpleshifts.dto.EmployeeResponse;
import com.rafalcaban.simpleshifts.entity.Employee;
import com.rafalcaban.simpleshifts.exception.EmployeeNotFoundException;
import com.rafalcaban.simpleshifts.mapper.EmployeeMapper;
import com.rafalcaban.simpleshifts.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;

    public List<EmployeeResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public EmployeeResponse getById(Long id) {
        Employee employee = repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        return mapper.toResponse(employee);
    }

    public EmployeeResponse create(EmployeeRequest employeeRequest) {
        Employee employee = mapper.toEntity(employeeRequest);
        Employee savedEmployee = repository.save(employee);

        return mapper.toResponse(savedEmployee);
    }

    public EmployeeResponse update(Long id, EmployeeRequest employeeRequest) {
        Employee employee = repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
        employee.update(employeeRequest.firstName(), employeeRequest.lastName(), employeeRequest.displayName());
        return mapper.toResponse(repository.save(employee));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
