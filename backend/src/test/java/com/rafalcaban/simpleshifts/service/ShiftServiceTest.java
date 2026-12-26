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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShiftServiceTest {

    @Mock
    private ShiftRepository repository;

    @Mock
    private EmployeeService employeeService;

    @Spy
    private ShiftMapper mapper;

    @InjectMocks
    private ShiftService service;

    private static final LocalDateTime STARTS_AT = LocalDateTime.of(2026, 1, 15, 8, 0);
    private static final LocalDateTime ENDS_AT = LocalDateTime.of(2026, 1, 15, 16, 0);

    @Test
    void shouldReturnShift() {
        Employee employee = new Employee("Jan", "Kowalski");
        ReflectionTestUtils.setField(employee, "id", 1L);

        Shift shift = new Shift(employee, STARTS_AT, ENDS_AT);
        ReflectionTestUtils.setField(shift, "id", 2L);
        Instant instant = Instant.now();
        ReflectionTestUtils.setField(shift, "createdAt", instant);

        when(repository.findById(2L)).thenReturn(Optional.of(shift));

        ShiftResponse response = service.getById(2L);

        assertThat(response.id()).isEqualTo(shift.getId());
        assertThat(response.employeeId()).isEqualTo(shift.getEmployee().getId());
        assertThat(response.startsAt()).isEqualTo(shift.getStartsAt());
        assertThat(response.endsAt()).isEqualTo(shift.getEndsAt());
        assertThat(response.createdAt()).isEqualTo(shift.getCreatedAt());
    }

    @Test
    void shouldThrowWhenShiftNotFound() {
        when(repository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(2L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Shift not found for id: 2");
    }

    @Test
    void shouldReturnAllShifts() {
        Employee jan = createEmployee(1L, "Jan", "Kowalski");
        Employee anna = createEmployee(2L, "Anna", "Nowak");
        when(repository.findAll()).thenReturn(List.of(createShift(10L, jan), createShift(11L, anna)));

        List<ShiftResponse> responses = service.getAll();

        assertThat(responses)
                .extracting(ShiftResponse::id)
                .containsExactly(10L, 11L);
    }

    @Test
    void shouldReturnShiftsOfGivenEmployee() {
        Employee jan = createEmployee(1L, "Jan", "Kowalski");
        when(repository.findByEmployeeId(1L)).thenReturn(List.of(createShift(10L, jan), createShift(11L, jan)));

        List<ShiftResponse> responses = service.getAllByEmployeeId(1L);

        assertThat(responses)
                .extracting(ShiftResponse::id)
                .containsExactly(10L, 11L);
    }

    @Test
    void shouldThrowWhenGettingShiftsOfMissingEmployee() {
        when(employeeService.getEntityById(99L))
                .thenThrow(new ResourceNotFoundException(ResourceType.EMPLOYEE, 99L));

        assertThatThrownBy(() -> service.getAllByEmployeeId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found for id: 99");
    }

    @Test
    void shouldCreateShift() {
        Employee jan = createEmployee(1L, "Jan", "Kowalski");
        when(employeeService.getEntityById(1L)).thenReturn(jan);
        when(repository.save(any(Shift.class))).thenAnswer(invocation -> {
            Shift shift = invocation.getArgument(0);
            ReflectionTestUtils.setField(shift, "id", 10L);
            return shift;
        });

        ShiftResponse response = service.create(new ShiftRequest(1L, STARTS_AT, ENDS_AT));

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.employeeId()).isEqualTo(1L);
        assertThat(response.startsAt()).isEqualTo(STARTS_AT);
        assertThat(response.endsAt()).isEqualTo(ENDS_AT);
    }

    @Test
    void shouldThrowWhenCreatingShiftForMissingEmployee() {
        when(employeeService.getEntityById(99L))
                .thenThrow(new ResourceNotFoundException(ResourceType.EMPLOYEE, 99L));

        assertThatThrownBy(() -> service.create(new ShiftRequest(99L, STARTS_AT, ENDS_AT)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found for id: 99");

        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCreatingOverlappingShift() {
        Employee jan = createEmployee(1L, "Jan", "Kowalski");
        when(employeeService.getEntityById(1L)).thenReturn(jan);
        when(repository.existsOverlappingShift(1L, STARTS_AT, ENDS_AT)).thenReturn(true);

        assertThatThrownBy(() -> service.create(new ShiftRequest(1L, STARTS_AT, ENDS_AT)))
                .isInstanceOf(ShiftOverlapException.class)
                .hasMessage("Employee already has a shift in this time range");

        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCreatingShiftForInactiveEmployee() {
        Employee jan = createEmployee(1L, "Jan", "Kowalski");
        jan.deactivate();
        when(employeeService.getEntityById(1L)).thenReturn(jan);

        assertThatThrownBy(() -> service.create(new ShiftRequest(1L, STARTS_AT, ENDS_AT)))
                .isInstanceOf(InactiveEmployeeException.class)
                .hasMessage("Inactive employee cannot get new shifts");

        verify(repository, never()).save(any());
    }

    @Test
    void shouldUpdateShift() {
        Employee jan = createEmployee(1L, "Jan", "Kowalski");
        Employee anna = createEmployee(2L, "Anna", "Nowak");
        Shift shift = createShift(10L, jan);
        ShiftRequest request = new ShiftRequest(2L, STARTS_AT.plusDays(1), ENDS_AT.plusDays(1));

        when(repository.findById(10L)).thenReturn(Optional.of(shift));
        when(employeeService.getEntityById(2L)).thenReturn(anna);
        when(repository.canUpdateShift(10L, 2L, request.startsAt(), request.endsAt())).thenReturn(true);
        when(repository.save(shift)).thenReturn(shift);

        ShiftResponse response = service.update(10L, request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.employeeId()).isEqualTo(request.employeeId());
        assertThat(response.startsAt()).isEqualTo(request.startsAt());
        assertThat(response.endsAt()).isEqualTo(request.endsAt());
    }

    @Test
    void shouldThrowWhenUpdatingMissingShift() {
        when(repository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(10L, new ShiftRequest(1L, STARTS_AT, ENDS_AT)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Shift not found for id: 10");

        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowWhenUpdatingShiftWithMissingEmployee() {
        Employee jan = createEmployee(1L, "Jan", "Kowalski");
        when(repository.findById(10L)).thenReturn(Optional.of(createShift(10L, jan)));
        when(employeeService.getEntityById(99L))
                .thenThrow(new ResourceNotFoundException(ResourceType.EMPLOYEE, 99L));

        assertThatThrownBy(() -> service.update(10L, new ShiftRequest(99L, STARTS_AT, ENDS_AT)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found for id: 99");

        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowWhenUpdatedShiftOverlapsAnotherOne() {
        Employee jan = createEmployee(1L, "Jan", "Kowalski");
        Shift shift = createShift(10L, jan);
        LocalDateTime newStartsAt = STARTS_AT.plusDays(1);
        LocalDateTime newEndsAt = ENDS_AT.plusDays(1);
        when(repository.findById(10L)).thenReturn(Optional.of(shift));
        when(employeeService.getEntityById(1L)).thenReturn(jan);
        when(repository.canUpdateShift(10L, 1L, newStartsAt, newEndsAt)).thenReturn(false);

        assertThatThrownBy(() -> service.update(10L, new ShiftRequest(1L, newStartsAt, newEndsAt)))
                .isInstanceOf(ShiftOverlapException.class)
                .hasMessage("Employee already has a shift in this time range");

        assertThat(shift.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(shift.getEndsAt()).isEqualTo(ENDS_AT);
        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowWhenMovingShiftToInactiveEmployee() {
        Employee jan = createEmployee(1L, "Jan", "Kowalski");
        Employee anna = createEmployee(2L, "Anna", "Nowak");
        anna.deactivate();
        Shift shift = createShift(10L, jan);
        when(repository.findById(10L)).thenReturn(Optional.of(shift));
        when(employeeService.getEntityById(2L)).thenReturn(anna);

        assertThatThrownBy(() -> service.update(10L, new ShiftRequest(2L, STARTS_AT, ENDS_AT)))
                .isInstanceOf(InactiveEmployeeException.class)
                .hasMessage("Inactive employee cannot get new shifts");

        assertThat(shift.getEmployee()).isSameAs(jan);
        verify(repository, never()).save(any());
    }

    @Test
    void shouldChangeTimesOfShiftWhenItsEmployeeIsInactive() {
        Employee anna = createEmployee(2L, "Anna", "Nowak");
        anna.deactivate();
        Shift shift = createShift(10L, anna);
        LocalDateTime newEndsAt = ENDS_AT.minusHours(4);
        when(repository.findById(10L)).thenReturn(Optional.of(shift));
        when(employeeService.getEntityById(2L)).thenReturn(anna);
        when(repository.canUpdateShift(10L, 2L, STARTS_AT, newEndsAt)).thenReturn(true);
        when(repository.save(shift)).thenReturn(shift);

        ShiftResponse response = service.update(10L, new ShiftRequest(2L, STARTS_AT, newEndsAt));

        assertThat(response.employeeId()).isEqualTo(2L);
        assertThat(response.endsAt()).isEqualTo(newEndsAt);
    }

    @Test
    void shouldDeleteShift() {
        when(repository.existsById(10L)).thenReturn(true);

        service.delete(10L);

        verify(repository).deleteById(10L);
    }

    @Test
    void shouldThrowWhenDeletingMissingShift() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Shift not found for id: 99");

        verify(repository, never()).deleteById(any());
    }

    private Employee createEmployee(Long id, String firstName, String lastName) {
        Employee employee = new Employee(firstName, lastName);
        ReflectionTestUtils.setField(employee, "id", id);
        return employee;
    }

    private Shift createShift(Long id, Employee employee) {
        Shift shift = new Shift(employee, STARTS_AT, ENDS_AT);
        ReflectionTestUtils.setField(shift, "id", id);
        return shift;
    }
}
