package com.rafalcaban.simpleshifts.controller;

import com.rafalcaban.simpleshifts.dto.ShiftRequest;
import com.rafalcaban.simpleshifts.dto.ShiftResponse;
import com.rafalcaban.simpleshifts.openapi.BadRequestResponse;
import com.rafalcaban.simpleshifts.openapi.ConflictResponse;
import com.rafalcaban.simpleshifts.openapi.NotFoundResponse;
import com.rafalcaban.simpleshifts.service.ShiftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Tag(name = "Shifts", description = "Operations on shifts")
@RestController
@RequestMapping("/api/v1/shifts")
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService service;

    @Operation(summary = "Get all shifts", description = "Returns all shifts or only the shifts of one employee")
    @ApiResponse(responseCode = "200", description = "List of shifts, may be empty")
    @NotFoundResponse
    @GetMapping
    public ResponseEntity<List<ShiftResponse>> getAll(
            @Parameter(description = "Id of the employee whose shifts to return")
            @RequestParam(required = false) Long employeeId) {
        if (employeeId == null) {
            return ResponseEntity.ok(service.getAll());
        }
        return ResponseEntity.ok(service.getAllByEmployeeId(employeeId));
    }

    @Operation(summary = "Get shift by id")
    @ApiResponse(responseCode = "200", description = "Shift found")
    @NotFoundResponse
    @GetMapping("/{id}")
    public ResponseEntity<ShiftResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(summary = "Create shift")
    @ApiResponse(responseCode = "201", description = "Shift created")
    @BadRequestResponse
    @NotFoundResponse
    @ConflictResponse
    @PostMapping
    public ResponseEntity<ShiftResponse> create(@Valid @RequestBody ShiftRequest shiftRequest) {
        ShiftResponse response = service.create(shiftRequest);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Update shift", description = "Replaces all editable fields of the shift")
    @ApiResponse(responseCode = "200", description = "Shift updated")
    @BadRequestResponse
    @NotFoundResponse
    @ConflictResponse
    @PutMapping("/{id}")
    public ResponseEntity<ShiftResponse> update(@PathVariable Long id, @Valid @RequestBody ShiftRequest shiftRequest) {
        return ResponseEntity.ok(service.update(id, shiftRequest));
    }

    @Operation(summary = "Delete shift by id")
    @ApiResponse(responseCode = "204", description = "Shift deleted")
    @NotFoundResponse
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
