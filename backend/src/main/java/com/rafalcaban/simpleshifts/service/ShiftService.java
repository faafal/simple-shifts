package com.rafalcaban.simpleshifts.service;

import com.rafalcaban.simpleshifts.dto.ShiftRequest;
import com.rafalcaban.simpleshifts.dto.ShiftResponse;
import com.rafalcaban.simpleshifts.entity.Employee;
import com.rafalcaban.simpleshifts.entity.Shift;
import com.rafalcaban.simpleshifts.exception.InactiveEmployeeException;
import com.rafalcaban.simpleshifts.exception.ResourceNotFoundException;
import com.rafalcaban.simpleshifts.exception.ResourceType;
import com.rafalcaban.simpleshifts.exception.ShiftOverlapException;
import com.rafalcaban.simpleshifts.mapper.ShiftMapper;
import com.rafalcaban.simpleshifts.repository.ShiftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository repository;
    private final ShiftMapper mapper;
    private final EmployeeService employeeService;

    /**
     * Returns all shifts.
     *
     * @return list of shifts, empty if there are none
     */
    public List<ShiftResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Returns all shifts of the given employee.
     *
     * @param employeeId id of the employee
     * @return list of shifts, empty if the employee has none
     * @throws ResourceNotFoundException if no employee with the given id exists
     */
    public List<ShiftResponse> getAllByEmployeeId(Long employeeId) {
        employeeService.getEntityById(employeeId);

        return repository.findByEmployeeId(employeeId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Returns the shift with the given id.
     *
     * @param id id of the shift
     * @return the found shift
     * @throws ResourceNotFoundException if no shift with the given id exists
     */
    public ShiftResponse getById(Long id) {
        Shift shift = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.SHIFT, id));
        return mapper.toResponse(shift);
    }

    /**
     * Creates a new shift.
     *
     * @param shiftRequest data of the new shift
     * @return the created shift with generated id and creation date
     * @throws ResourceNotFoundException if the employee from the request does not exist
     * @throws IllegalArgumentException  if the end time is not after the start time
     * @throws InactiveEmployeeException if the employee is inactive
     * @throws ShiftOverlapException     if the employee already has a shift in this time range
     */
    public ShiftResponse create(ShiftRequest shiftRequest) {
        Employee employee = employeeService.getEntityById(shiftRequest.employeeId());
        if (!employee.isActive()) {
            throw new InactiveEmployeeException();
        }
        Shift shift = mapper.toEntity(shiftRequest, employee);
        if (repository.existsOverlappingShift(employee.getId(), shift.getStartsAt(), shift.getEndsAt())) {
            throw new ShiftOverlapException();
        }
        Shift savedShift = repository.save(shift);

        return mapper.toResponse(savedShift);
    }

    /**
     * Replaces the employee and the times of an existing shift. The id and creation date stay unchanged.
     * The times can be changed even if the employee of the shift is inactive.
     *
     * @param id           id of the shift to update
     * @param shiftRequest new data of the shift
     * @return the updated shift
     * @throws ResourceNotFoundException if the shift or the employee from the request does not exist
     * @throws IllegalArgumentException  if the end time is not after the start time
     * @throws InactiveEmployeeException if the shift is moved to an inactive employee
     * @throws ShiftOverlapException     if the employee already has another shift in this time range
     */
    public ShiftResponse update(Long id, ShiftRequest shiftRequest) {
        Shift shift = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.SHIFT, id));
        Employee employee = employeeService.getEntityById(shiftRequest.employeeId());
        boolean employeeChanged = !shift.getEmployee().getId().equals(employee.getId());
        if (employeeChanged && !employee.isActive()) {
            throw new InactiveEmployeeException();
        }
        if (!repository.canUpdateShift(id, employee.getId(), shiftRequest.startsAt(), shiftRequest.endsAt())) {
            throw new ShiftOverlapException();
        }
        shift.update(employee, shiftRequest.startsAt(), shiftRequest.endsAt());

        return mapper.toResponse(repository.save(shift));
    }

    /**
     * Deletes the shift with the given id.
     *
     * @param id id of the shift to delete
     * @throws ResourceNotFoundException if no shift with the given id exists
     */
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(ResourceType.SHIFT, id);
        }
        repository.deleteById(id);
    }
}
