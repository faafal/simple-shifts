package com.rafalcaban.simpleshifts.controller;

import com.rafalcaban.simpleshifts.dto.EmployeeRequest;
import com.rafalcaban.simpleshifts.dto.EmployeeResponse;
import com.rafalcaban.simpleshifts.openapi.BadRequestResponse;
import com.rafalcaban.simpleshifts.openapi.NotFoundResponse;
import com.rafalcaban.simpleshifts.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Tag(name = "Employees", description = "Operations on employees")
@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService service;

    @Operation(summary = "Get all employees")
    @ApiResponse(responseCode = "200", description = "List of employees, may be empty")
    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @Operation(summary = "Get employee by id")
    @ApiResponse(responseCode = "200", description = "Employee found")
    @NotFoundResponse
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(summary = "Create employee")
    @ApiResponse(responseCode = "201", description = "Employee created")
    @BadRequestResponse
    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest employeeRequest) {
        EmployeeResponse response = service.create(employeeRequest);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Update employee", description = "Replaces all editable fields of the employee")
    @ApiResponse(responseCode = "200", description = "Employee updated")
    @BadRequestResponse
    @NotFoundResponse
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest employeeRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(service.update(id, employeeRequest));
    }

    @Operation(summary = "Activate employee", description = "Can be repeated safely, an employee that is already active stays active")
    @ApiResponse(responseCode = "200", description = "Employee is active")
    @NotFoundResponse
    @PostMapping("/{id}/activate")
    public ResponseEntity<EmployeeResponse> activate(@PathVariable Long id) {
        return ResponseEntity.ok(service.activate(id));
    }

    @Operation(summary = "Deactivate employee", description = "Can be repeated safely, an employee that is already inactive stays inactive")
    @ApiResponse(responseCode = "200", description = "Employee is inactive")
    @NotFoundResponse
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<EmployeeResponse> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(service.deactivate(id));
    }

    @Operation(summary = "Delete employee by id",
            description = "Replaces the personal data with neutral values, cannot be undone. Shifts of the employee stay unchanged")
    @ApiResponse(responseCode = "204", description = "Personal data of the employee removed")
    @NotFoundResponse
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> anonymize(@PathVariable Long id) {
        service.anonymize(id);
        return ResponseEntity.noContent().build();
    }
}
