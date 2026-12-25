package com.rafalcaban.simpleshifts.mapper;

import com.rafalcaban.simpleshifts.dto.ShiftRequest;
import com.rafalcaban.simpleshifts.dto.ShiftResponse;
import com.rafalcaban.simpleshifts.entity.Employee;
import com.rafalcaban.simpleshifts.entity.Shift;
import com.rafalcaban.simpleshifts.validation.ValidationMessages;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ShiftMapper {

    public Shift toEntity(ShiftRequest shiftRequest, Employee employee) {
        if (!Objects.equals(shiftRequest.employeeId(), employee.getId())) {
            throw new IllegalArgumentException(ValidationMessages.EMPLOYEE_ID_MISMATCH);
        }
        return new Shift(employee, shiftRequest.startsAt(), shiftRequest.endsAt());
    }

    public ShiftResponse toResponse(Shift shift) {
        return new ShiftResponse(
                shift.getId(),
                shift.getEmployee().getId(),
                shift.getStartsAt(),
                shift.getEndsAt(),
                shift.getCreatedAt()
        );
    }
}
