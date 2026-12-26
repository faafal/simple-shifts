package com.rafalcaban.simpleshifts.controller;

import com.rafalcaban.simpleshifts.dto.EmployeeRequest;
import com.rafalcaban.simpleshifts.dto.EmployeeResponse;
import com.rafalcaban.simpleshifts.exception.ResourceNotFoundException;
import com.rafalcaban.simpleshifts.exception.ResourceType;
import com.rafalcaban.simpleshifts.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService service;

    @Test
    void shouldReturnAllEmployees() throws Exception {
        Instant janCreatedAt = Instant.parse("2026-01-15T10:00:00Z");
        Instant annaCreatedAt = Instant.parse("2026-02-20T12:30:00Z");
        when(service.getAll()).thenReturn(List.of(
                new EmployeeResponse(1L, "Jan", "Kowalski", "Janek", true, janCreatedAt),
                new EmployeeResponse(2L, "Anna", "Nowak", "Ania", false, annaCreatedAt)));

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Jan"))
                .andExpect(jsonPath("$[0].lastName").value("Kowalski"))
                .andExpect(jsonPath("$[0].displayName").value("Janek"))
                .andExpect(jsonPath("$[0].active").value(true))
                .andExpect(jsonPath("$[0].createdAt").value("2026-01-15T10:00:00Z"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].firstName").value("Anna"))
                .andExpect(jsonPath("$[1].lastName").value("Nowak"))
                .andExpect(jsonPath("$[1].displayName").value("Ania"))
                .andExpect(jsonPath("$[1].active").value(false))
                .andExpect(jsonPath("$[1].createdAt").value("2026-02-20T12:30:00Z"));
    }

    @Test
    void shouldReturnEmptyListWhenNoEmployees() throws Exception {
        when(service.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnEmployeeWhenFound() throws Exception {
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        when(service.getById(50L))
                .thenReturn(new EmployeeResponse(50L, "Jan", "Kowalski", "Janek", true, createdAt));

        mockMvc.perform(get("/api/v1/employees/50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(50))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.displayName").value("Janek"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt").value("2026-01-15T10:00:00Z"));
    }

    @Test
    void shouldReturnNotFoundWhenEmployeeDoesNotExist() throws Exception {
        when(service.getById(99L)).thenThrow(new ResourceNotFoundException(ResourceType.EMPLOYEE, 99L));

        mockMvc.perform(get("/api/v1/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Employee not found for id: 99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldCreateEmployee() throws Exception {
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        when(service.create(new EmployeeRequest("Jan", "Kowalski", "Janek")))
                .thenReturn(new EmployeeResponse(1L, "Jan", "Kowalski", "Janek", true, createdAt));

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Jan",
                                  "lastName": "Kowalski",
                                  "displayName": "Janek"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/employees/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.displayName").value("Janek"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt").value("2026-01-15T10:00:00Z"));
    }

    @ParameterizedTest
    @CsvSource({
            "'', Kowalski, Janek",
            "'   ', Kowalski, Janek",
            "Jan, '', Janek",
            "Jan, '   ', Janek",
            "Jan, Kowalski, ''",
            "Jan, Kowalski, '   '"
    })
    void shouldReturnBadRequestWhenAnyNameIsBlank(String firstName, String lastName, String displayName)
            throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "%s",
                                  "lastName": "%s",
                                  "displayName": "%s"
                                }
                                """.formatted(firstName, lastName, displayName)))
                .andExpect(status().isBadRequest());

        verify(service, never()).create(any(EmployeeRequest.class));
    }

    @Test
    void shouldReportAllInvalidFieldsAtOnce() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "",
                                  "lastName": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors.firstName").value("First name must not be blank"))
                .andExpect(jsonPath("$.errors.lastName").value("Last name must not be blank"));
    }

    @Test
    void shouldUpdateEmployeeWhenFound() throws Exception {
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        when(service.update(1L, new EmployeeRequest("Maria", "Nowak", "Marysia")))
                .thenReturn(new EmployeeResponse(1L, "Maria", "Nowak", "Marysia", true, createdAt));

        mockMvc.perform(put("/api/v1/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Maria",
                                  "lastName": "Nowak",
                                  "displayName": "Marysia"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Maria"))
                .andExpect(jsonPath("$.lastName").value("Nowak"))
                .andExpect(jsonPath("$.displayName").value("Marysia"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt").value("2026-01-15T10:00:00Z"));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingEmployeeThatDoesNotExist() throws Exception {
        when(service.update(99L, new EmployeeRequest("Maria", "Nowak", "Marysia")))
                .thenThrow(new ResourceNotFoundException(ResourceType.EMPLOYEE, 99L));

        mockMvc.perform(put("/api/v1/employees/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Maria",
                                  "lastName": "Nowak",
                                  "displayName": "Marysia"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Employee not found for id: 99"));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingWithBlankName() throws Exception {
        mockMvc.perform(put("/api/v1/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "",
                                  "lastName": "Nowak",
                                  "displayName": "Marysia"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(service, never()).update(any(), any());
    }

    @Test
    void shouldActivateEmployeeWhenFound() throws Exception {
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        when(service.activate(50L))
                .thenReturn(new EmployeeResponse(50L, "Jan", "Kowalski", "Janek", true, createdAt));

        mockMvc.perform(post("/api/v1/employees/50/activate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(50))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldReturnNotFoundWhenActivatingEmployeeThatDoesNotExist() throws Exception {
        when(service.activate(99L)).thenThrow(new ResourceNotFoundException(ResourceType.EMPLOYEE, 99L));

        mockMvc.perform(post("/api/v1/employees/99/activate"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Employee not found for id: 99"));
    }

    @Test
    void shouldDeactivateEmployeeWhenFound() throws Exception {
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        when(service.deactivate(50L))
                .thenReturn(new EmployeeResponse(50L, "Jan", "Kowalski", "Janek", false, createdAt));

        mockMvc.perform(post("/api/v1/employees/50/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(50))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void shouldReturnNotFoundWhenDeactivatingEmployeeThatDoesNotExist() throws Exception {
        when(service.deactivate(99L)).thenThrow(new ResourceNotFoundException(ResourceType.EMPLOYEE, 99L));

        mockMvc.perform(post("/api/v1/employees/99/deactivate"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Employee not found for id: 99"));
    }

    @Test
    void shouldAnonymizeEmployeeWhenDeleted() throws Exception {
        mockMvc.perform(delete("/api/v1/employees/50"))
                .andExpect(status().isNoContent());

        verify(service).anonymize(50L);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingEmployeeThatDoesNotExist() throws Exception {
        doThrow(new ResourceNotFoundException(ResourceType.EMPLOYEE, 99L)).when(service).anonymize(99L);

        mockMvc.perform(delete("/api/v1/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Employee not found for id: 99"));
    }
}
