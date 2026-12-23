package com.rafalcaban.simpleshifts.service;

import com.rafalcaban.simpleshifts.dto.EmployeeResponse;
import com.rafalcaban.simpleshifts.entity.Employee;
import com.rafalcaban.simpleshifts.exception.EmployeeNotFoundException;
import com.rafalcaban.simpleshifts.mapper.EmployeeMapper;
import com.rafalcaban.simpleshifts.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repository;

    @Spy
    private EmployeeMapper mapper;

    @InjectMocks
    private EmployeeService service;

    @Test
    void shouldReturnEmployeeWhenFound() {
        Employee employee = new Employee("Jan", "Kowalski");
        ReflectionTestUtils.setField(employee, "id", 50L);
        when(repository.findById(50L)).thenReturn(Optional.of(employee));

        EmployeeResponse response = service.getById(50L);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(50L);
    }

    @Test
    void shouldThrowWhenEmployeeNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessage("Employee not found for id: 99");
    }

    @Test
    void shouldReturnAllEmployees() {
        when(repository.findAll()).thenReturn(List.of(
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
        when(repository.findAll()).thenReturn(List.of());

        List<EmployeeResponse> responses = service.getAll();

        assertThat(responses).isEmpty();
    }
}
