package com.rafalcaban.simpleshifts.service;

import com.rafalcaban.simpleshifts.dto.EmployeeRequest;
import com.rafalcaban.simpleshifts.dto.EmployeeResponse;
import com.rafalcaban.simpleshifts.entity.Employee;
import com.rafalcaban.simpleshifts.exception.ResourceNotFoundException;
import com.rafalcaban.simpleshifts.exception.ResourceType;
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

    /**
     * Returns all employees.
     *
     * @return list of employees, empty if there are none
     */
    public List<EmployeeResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Returns the employee with the given id.
     *
     * @param id id of the employee
     * @return the found employee
     * @throws ResourceNotFoundException if no employee with the given id exists
     */
    public EmployeeResponse getById(Long id) {
        Employee employee = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.EMPLOYEE, id));

        return mapper.toResponse(employee);
    }

    /**
     * Creates a new employee.
     * If the display name is not provided, it is built from the first and last name.
     *
     * @param employeeRequest data of the new employee
     * @return the created employee with generated id and creation date
     * @throws IllegalArgumentException if any of the provided names is blank
     */
    public EmployeeResponse create(EmployeeRequest employeeRequest) {
        Employee employee = mapper.toEntity(employeeRequest);
        Employee savedEmployee = repository.save(employee);

        return mapper.toResponse(savedEmployee);
    }

    /**
     * Replaces the names of an existing employee. The id and creation date stay unchanged.
     * If the display name is not provided, it is rebuilt from the new first and last name,
     * even if the employee had a custom one before.
     *
     * @param id              id of the employee to update
     * @param employeeRequest new data of the employee
     * @return the updated employee
     * @throws ResourceNotFoundException if no employee with the given id exists
     * @throws IllegalArgumentException  if any of the provided names is blank
     */
    public EmployeeResponse update(Long id, EmployeeRequest employeeRequest) {
        Employee employee = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(ResourceType.EMPLOYEE, id));
        employee.update(employeeRequest.firstName(), employeeRequest.lastName(), employeeRequest.displayName());
        return mapper.toResponse(repository.save(employee));
    }

    /**
     * Activates the employee with the given id. Does nothing if the employee is already active.
     *
     * @param id id of the employee to activate
     * @return the active employee
     * @throws ResourceNotFoundException if no employee with the given id exists
     */
    public EmployeeResponse activate(Long id) {
        Employee employee = getEntityById(id);
        employee.activate();

        return mapper.toResponse(repository.save(employee));
    }

    /**
     * Deactivates the employee with the given id. Does nothing if the employee is already inactive.
     *
     * @param id id of the employee to deactivate
     * @return the inactive employee
     * @throws ResourceNotFoundException if no employee with the given id exists
     */
    public EmployeeResponse deactivate(Long id) {
        Employee employee = getEntityById(id);
        employee.deactivate();

        return mapper.toResponse(repository.save(employee));
    }

    /**
     * Deletes the employee with the given id.
     *
     * @param id id of the employee to delete
     * @throws ResourceNotFoundException if no employee with the given id exists
     */
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(ResourceType.EMPLOYEE, id);
        }
        repository.deleteById(id);
    }

    /**
     * Returns the employee entity with the given id, for use by other services.
     *
     * @param id id of the employee
     * @return the found employee entity
     * @throws ResourceNotFoundException if no employee with the given id exists
     */
    Employee getEntityById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(ResourceType.EMPLOYEE, id));
    }
}
