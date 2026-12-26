package com.rafalcaban.simpleshifts.controller;

import com.rafalcaban.simpleshifts.dto.ShiftRequest;
import com.rafalcaban.simpleshifts.dto.ShiftResponse;
import com.rafalcaban.simpleshifts.exception.InactiveEmployeeException;
import com.rafalcaban.simpleshifts.exception.ResourceNotFoundException;
import com.rafalcaban.simpleshifts.exception.ResourceType;
import com.rafalcaban.simpleshifts.exception.ShiftOverlapException;
import com.rafalcaban.simpleshifts.service.ShiftService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDateTime;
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

@WebMvcTest(ShiftController.class)
class ShiftControllerTest {

    private static final LocalDateTime STARTS_AT = LocalDateTime.of(2026, 1, 15, 8, 0);
    private static final LocalDateTime ENDS_AT = LocalDateTime.of(2026, 1, 15, 16, 0);
    private static final Instant CREATED_AT = Instant.parse("2026-01-10T10:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShiftService service;

    @Test
    void shouldReturnAllShifts() throws Exception {
        when(service.getAll()).thenReturn(List.of(
                new ShiftResponse(10L, 1L, STARTS_AT, ENDS_AT, CREATED_AT),
                new ShiftResponse(11L, 2L, STARTS_AT.plusDays(1), ENDS_AT.plusDays(1), CREATED_AT)));

        mockMvc.perform(get("/api/v1/shifts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].employeeId").value(1))
                .andExpect(jsonPath("$[0].startsAt").value("2026-01-15T08:00:00"))
                .andExpect(jsonPath("$[0].endsAt").value("2026-01-15T16:00:00"))
                .andExpect(jsonPath("$[0].createdAt").value("2026-01-10T10:00:00Z"))
                .andExpect(jsonPath("$[1].id").value(11))
                .andExpect(jsonPath("$[1].employeeId").value(2))
                .andExpect(jsonPath("$[1].startsAt").value("2026-01-16T08:00:00"))
                .andExpect(jsonPath("$[1].endsAt").value("2026-01-16T16:00:00"))
                .andExpect(jsonPath("$[1].createdAt").value("2026-01-10T10:00:00Z"));
    }

    @Test
    void shouldReturnEmptyListWhenNoShifts() throws Exception {
        when(service.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/shifts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnShiftsOfGivenEmployee() throws Exception {
        when(service.getAllByEmployeeId(1L)).thenReturn(List.of(
                new ShiftResponse(10L, 1L, STARTS_AT, ENDS_AT, CREATED_AT),
                new ShiftResponse(11L, 1L, STARTS_AT.plusDays(1), ENDS_AT.plusDays(1), CREATED_AT)));

        mockMvc.perform(get("/api/v1/shifts").param("employeeId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].employeeId").value(1))
                .andExpect(jsonPath("$[1].id").value(11))
                .andExpect(jsonPath("$[1].employeeId").value(1));

        verify(service, never()).getAll();
    }

    @Test
    void shouldReturnEmptyListWhenEmployeeHasNoShifts() throws Exception {
        when(service.getAllByEmployeeId(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/shifts").param("employeeId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(service).getAllByEmployeeId(1L);
    }

    @Test
    void shouldReturnNotFoundWhenGettingShiftsOfMissingEmployee() throws Exception {
        when(service.getAllByEmployeeId(99L))
                .thenThrow(new ResourceNotFoundException(ResourceType.EMPLOYEE, 99L));

        mockMvc.perform(get("/api/v1/shifts").param("employeeId", "99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Employee not found for id: 99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldReturnShiftWhenFound() throws Exception {
        when(service.getById(10L)).thenReturn(new ShiftResponse(10L, 1L, STARTS_AT, ENDS_AT, CREATED_AT));

        mockMvc.perform(get("/api/v1/shifts/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.employeeId").value(1))
                .andExpect(jsonPath("$.startsAt").value("2026-01-15T08:00:00"))
                .andExpect(jsonPath("$.endsAt").value("2026-01-15T16:00:00"))
                .andExpect(jsonPath("$.createdAt").value("2026-01-10T10:00:00Z"));
    }

    @Test
    void shouldReturnNotFoundWhenShiftDoesNotExist() throws Exception {
        when(service.getById(99L)).thenThrow(new ResourceNotFoundException(ResourceType.SHIFT, 99L));

        mockMvc.perform(get("/api/v1/shifts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Shift not found for id: 99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldCreateShift() throws Exception {
        when(service.create(new ShiftRequest(1L, STARTS_AT, ENDS_AT)))
                .thenReturn(new ShiftResponse(10L, 1L, STARTS_AT, ENDS_AT, CREATED_AT));

        mockMvc.perform(post("/api/v1/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": 1,
                                  "startsAt": "2026-01-15T08:00:00",
                                  "endsAt": "2026-01-15T16:00:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/shifts/10"))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.employeeId").value(1))
                .andExpect(jsonPath("$.startsAt").value("2026-01-15T08:00:00"))
                .andExpect(jsonPath("$.endsAt").value("2026-01-15T16:00:00"))
                .andExpect(jsonPath("$.createdAt").value("2026-01-10T10:00:00Z"));
    }

    @Test
    void shouldReturnBadRequestWhenShiftEndsBeforeItStarts() throws Exception {
        mockMvc.perform(post("/api/v1/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": 1,
                                  "startsAt": "2026-01-15T16:00:00",
                                  "endsAt": "2026-01-15T08:00:00"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors.endsAt").value("End time must be after start time"));

        verify(service, never()).create(any(ShiftRequest.class));
    }

    @Test
    void shouldReturnNotFoundWhenCreatingShiftForMissingEmployee() throws Exception {
        when(service.create(new ShiftRequest(99L, STARTS_AT, ENDS_AT)))
                .thenThrow(new ResourceNotFoundException(ResourceType.EMPLOYEE, 99L));

        mockMvc.perform(post("/api/v1/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": 99,
                                  "startsAt": "2026-01-15T08:00:00",
                                  "endsAt": "2026-01-15T16:00:00"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Employee not found for id: 99"));
    }

    @Test
    void shouldUpdateShift() throws Exception {
        when(service.update(10L, new ShiftRequest(2L, STARTS_AT, ENDS_AT)))
                .thenReturn(new ShiftResponse(10L, 2L, STARTS_AT, ENDS_AT, CREATED_AT));

        mockMvc.perform(put("/api/v1/shifts/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": 2,
                                  "startsAt": "2026-01-15T08:00:00",
                                  "endsAt": "2026-01-15T16:00:00"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.employeeId").value(2))
                .andExpect(jsonPath("$.startsAt").value("2026-01-15T08:00:00"))
                .andExpect(jsonPath("$.endsAt").value("2026-01-15T16:00:00"))
                .andExpect(jsonPath("$.createdAt").value("2026-01-10T10:00:00Z"));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatedShiftEndsBeforeItStarts() throws Exception {
        mockMvc.perform(put("/api/v1/shifts/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": 1,
                                  "startsAt": "2026-01-15T16:00:00",
                                  "endsAt": "2026-01-15T08:00:00"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors.endsAt").value("End time must be after start time"));

        verify(service, never()).update(any(), any());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingShift() throws Exception {
        when(service.update(99L, new ShiftRequest(1L, STARTS_AT, ENDS_AT)))
                .thenThrow(new ResourceNotFoundException(ResourceType.SHIFT, 99L));

        mockMvc.perform(put("/api/v1/shifts/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": 1,
                                  "startsAt": "2026-01-15T08:00:00",
                                  "endsAt": "2026-01-15T16:00:00"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Shift not found for id: 99"));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingShiftWithMissingEmployee() throws Exception {
        when(service.update(10L, new ShiftRequest(99L, STARTS_AT, ENDS_AT)))
                .thenThrow(new ResourceNotFoundException(ResourceType.EMPLOYEE, 99L));

        mockMvc.perform(put("/api/v1/shifts/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": 99,
                                  "startsAt": "2026-01-15T08:00:00",
                                  "endsAt": "2026-01-15T16:00:00"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Employee not found for id: 99"));
    }

    @Test
    void shouldDeleteShift() throws Exception {
        mockMvc.perform(delete("/api/v1/shifts/10"))
                .andExpect(status().isNoContent());

        verify(service).delete(10L);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingShift() throws Exception {
        doThrow(new ResourceNotFoundException(ResourceType.SHIFT, 99L)).when(service).delete(99L);

        mockMvc.perform(delete("/api/v1/shifts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Shift not found for id: 99"));
    }

    @Test
    void shouldReturnConflictWhenCreatedShiftOverlapsAnotherOne() throws Exception {
        when(service.create(new ShiftRequest(1L, STARTS_AT, ENDS_AT)))
                .thenThrow(new ShiftOverlapException());

        mockMvc.perform(post("/api/v1/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": 1,
                                  "startsAt": "2026-01-15T08:00:00",
                                  "endsAt": "2026-01-15T16:00:00"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Employee already has a shift in this time range"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldReturnConflictWhenUpdatedShiftOverlapsAnotherOne() throws Exception {
        when(service.update(10L, new ShiftRequest(1L, STARTS_AT, ENDS_AT)))
                .thenThrow(new ShiftOverlapException());

        mockMvc.perform(put("/api/v1/shifts/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": 1,
                                  "startsAt": "2026-01-15T08:00:00",
                                  "endsAt": "2026-01-15T16:00:00"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Employee already has a shift in this time range"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldReturnConflictWhenCreatingShiftForInactiveEmployee() throws Exception {
        when(service.create(new ShiftRequest(1L, STARTS_AT, ENDS_AT)))
                .thenThrow(new InactiveEmployeeException());

        mockMvc.perform(post("/api/v1/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": 1,
                                  "startsAt": "2026-01-15T08:00:00",
                                  "endsAt": "2026-01-15T16:00:00"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Inactive employee cannot get new shifts"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldReturnConflictWhenMovingShiftToInactiveEmployee() throws Exception {
        when(service.update(10L, new ShiftRequest(1L, STARTS_AT, ENDS_AT)))
                .thenThrow(new InactiveEmployeeException());

        mockMvc.perform(put("/api/v1/shifts/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": 1,
                                  "startsAt": "2026-01-15T08:00:00",
                                  "endsAt": "2026-01-15T16:00:00"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Inactive employee cannot get new shifts"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
