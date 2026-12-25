package com.rafalcaban.simpleshifts.service;

import com.rafalcaban.simpleshifts.dto.ShiftRequest;
import com.rafalcaban.simpleshifts.dto.ShiftResponse;
import com.rafalcaban.simpleshifts.entity.Employee;
import com.rafalcaban.simpleshifts.entity.Shift;
import com.rafalcaban.simpleshifts.exception.ResourceNotFoundException;
import com.rafalcaban.simpleshifts.exception.ResourceType;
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

    public List<ShiftResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public List<ShiftResponse> getAllByEmployeeId(Long employeeId) {
        employeeService.getEntityById(employeeId);

        return repository.findByEmployeeId(employeeId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    public ShiftResponse getById(Long id) {
        Shift shift = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.SHIFT, id));
        return mapper.toResponse(shift);
    }

    public ShiftResponse create(ShiftRequest shiftRequest) {
        Employee employee = employeeService.getEntityById(shiftRequest.employeeId());
        Shift shift = mapper.toEntity(shiftRequest, employee);
        Shift savedShift = repository.save(shift);

        return mapper.toResponse(savedShift);
    }

    public ShiftResponse update(Long id, ShiftRequest shiftRequest) {
        Shift shift = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.SHIFT, id));
        Employee employee = employeeService.getEntityById(shiftRequest.employeeId());
        shift.update(employee, shiftRequest.startsAt(), shiftRequest.endsAt());

        return mapper.toResponse(repository.save(shift));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(ResourceType.SHIFT, id);
        }
        repository.deleteById(id);
    }
}
