package com.rafalcaban.simpleshifts.service;

import com.rafalcaban.simpleshifts.dto.EmployeeRequest;
import com.rafalcaban.simpleshifts.dto.EmployeeResponse;
import com.rafalcaban.simpleshifts.entity.Employee;
import com.rafalcaban.simpleshifts.exception.ResourceNotFoundException;
import com.rafalcaban.simpleshifts.mapper.EmployeeMapper;
import com.rafalcaban.simpleshifts.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repository;

    @Spy
    private EmployeeMapper mapper;

    @InjectMocks
    private EmployeeService service;

    @Test
    void shouldReturnAllEmployees() {
        when(repository.findAllByAnonymizedAtIsNull()).thenReturn(List.of(
                new Employee("Jan", "Kowalski"),
                new Employee("Anna", "Nowak")));

        List<EmployeeResponse> responses = service.getAll();

        assertThat(responses).hasSize(2);
        assertThat(responses)
                .extracting(EmployeeResponse::firstName)
                .containsExactly("Jan", "Anna");
    }

    @Test
    void shouldReturnEmptyListWhenNoEmployees() {
        when(repository.findAllByAnonymizedAtIsNull()).thenReturn(List.of());

        List<EmployeeResponse> responses = service.getAll();

        assertThat(responses).isEmpty();
    }

    @Test
    void shouldReturnEmployeeWhenFound() {
        Employee employee = new Employee("Jan", "Kowalski");
        ReflectionTestUtils.setField(employee, "id", 50L);
        when(repository.findByIdAndAnonymizedAtIsNull(50L)).thenReturn(Optional.of(employee));

        EmployeeResponse response = service.getById(50L);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(50L);
    }

    @Test
    void shouldThrowWhenEmployeeNotFound() {
        when(repository.findByIdAndAnonymizedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found for id: 99");
    }

    @Test
    void shouldCreateEmployee() {
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        Employee savedEmployee = new Employee("Jan", "Kowalski");
        ReflectionTestUtils.setField(savedEmployee, "id", 1L);
        ReflectionTestUtils.setField(savedEmployee, "createdAt", createdAt);
        when(repository.save(any(Employee.class))).thenReturn(savedEmployee);

        EmployeeResponse response = service.create(new EmployeeRequest("Jan", "Kowalski", null));

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.firstName()).isEqualTo("Jan");
        assertThat(response.lastName()).isEqualTo("Kowalski");
        assertThat(response.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void shouldNotSaveEmployeeWhenFirstNameIsBlank() {
        EmployeeRequest request = new EmployeeRequest("", "Kowalski", null);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("First name must not be blank");

        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void shouldUpdateEmployeeAndSaveItToDb() {
        Employee employee = new Employee("Jan", "Nowak");
        ReflectionTestUtils.setField(employee, "id", 1L);

        when(repository.findByIdAndAnonymizedAtIsNull(1L)).thenReturn(Optional.of(employee));
        when(repository.save(employee)).thenReturn(employee);

        EmployeeResponse employeeResponse = service.update(1L, new EmployeeRequest("Maria", "Nowak", "Maria Nowak"));

        assertThat(employeeResponse.firstName()).isEqualTo("Maria");
        assertThat(employeeResponse.lastName()).isEqualTo("Nowak");
        assertThat(employeeResponse.displayName()).isEqualTo("Maria Nowak");
        assertThat(employeeResponse.id()).isEqualTo(1L);
    }

    @Test
    void shouldThrowWhenUpdatingEmployeeThatDoesNotExist() {
        when(repository.findByIdAndAnonymizedAtIsNull(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(1L, new EmployeeRequest("Jan", "Nowak", "Jan Nowak")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found for id: 1");
        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenNameIsBlank() {
        EmployeeRequest employeeToUpdate = new EmployeeRequest(" ", "Nowak", "Jan Nowak");

        Employee employee = new Employee("Jan", "Nowak");
        ReflectionTestUtils.setField(employee, "id", 1L);

        when(repository.findByIdAndAnonymizedAtIsNull(1L)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> service.update(1L, employeeToUpdate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("First name must not be blank");
        verify(repository, never()).save(any());
    }

    @Test
    void shouldActivateEmployeeAndSaveItToDb() {
        Employee employee = new Employee("Jan", "Kowalski");
        employee.deactivate();
        when(repository.findByIdAndAnonymizedAtIsNull(50L)).thenReturn(Optional.of(employee));
        when(repository.save(employee)).thenReturn(employee);

        EmployeeResponse response = service.activate(50L);

        assertThat(response.active()).isTrue();
        verify(repository).save(employee);
    }

    @Test
    void shouldThrowWhenActivatingEmployeeThatDoesNotExist() {
        when(repository.findByIdAndAnonymizedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.activate(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found for id: 99");
        verify(repository, never()).save(any());
    }

    @Test
    void shouldDeactivateEmployeeAndSaveItToDb() {
        Employee employee = new Employee("Jan", "Kowalski");
        when(repository.findByIdAndAnonymizedAtIsNull(50L)).thenReturn(Optional.of(employee));
        when(repository.save(employee)).thenReturn(employee);

        EmployeeResponse response = service.deactivate(50L);

        assertThat(response.active()).isFalse();
        verify(repository).save(employee);
    }

    @Test
    void shouldThrowWhenDeactivatingEmployeeThatDoesNotExist() {
        when(repository.findByIdAndAnonymizedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deactivate(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found for id: 99");
        verify(repository, never()).save(any());
    }

    @Test
    void shouldAnonymizeEmployeeAndSaveItToDb() {
        Employee employee = new Employee("Jan", "Kowalski");
        when(repository.findByIdAndAnonymizedAtIsNull(50L)).thenReturn(Optional.of(employee));

        service.anonymize(50L);

        assertThat(employee.getDisplayName()).isEqualTo("Deleted employee");
        assertThat(employee.getAnonymizedAt()).isNotNull();
        verify(repository).save(employee);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void shouldThrowWhenAnonymizingEmployeeThatDoesNotExist() {
        when(repository.findByIdAndAnonymizedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.anonymize(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found for id: 99");

        verify(repository, never()).save(any());
    }

    @Test
    void shouldReturnEntityWhenFound() {
        Employee employee = new Employee("Jan", "Kowalski");
        when(repository.findByIdAndAnonymizedAtIsNull(50L)).thenReturn(Optional.of(employee));

        Employee found = service.getEntityById(50L);

        assertThat(found).isSameAs(employee);
    }

    @Test
    void shouldThrowWhenEntityNotFound() {
        when(repository.findByIdAndAnonymizedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getEntityById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found for id: 99");
    }
}
