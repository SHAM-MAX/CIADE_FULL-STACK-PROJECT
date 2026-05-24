package com.cms.controller;

import com.cms.dto.ApiResponse;
import com.cms.dto.ApiResponses;
import com.cms.dto.EmployeeDTO;
import com.cms.dto.EmployeeRequest;
import com.cms.dto.MachineAccessRequest;
import com.cms.security.SecurityConstants;
import com.cms.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
@Validated
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    @PreAuthorize(SecurityConstants.ADMIN_ONLY)
    @Operation(summary = "Get employee directory")
    public ResponseEntity<ApiResponse<List<EmployeeDTO>>> getEmployees() {
        return ApiResponses.ok("Employees retrieved", employeeService.getEmployees());
    }

    @PostMapping
    @PreAuthorize(SecurityConstants.ADMIN_ONLY)
    @Operation(summary = "Create employee")
    public ResponseEntity<ApiResponse<EmployeeDTO>> createEmployee(
            @Valid @RequestBody EmployeeRequest request
    ) {
        return ApiResponses.created("Employee created", employeeService.createEmployee(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize(SecurityConstants.ADMIN_ONLY)
    @Operation(summary = "Update employee")
    public ResponseEntity<ApiResponse<EmployeeDTO>> updateEmployee(
            @PathVariable @Positive Long id,
            @Valid @RequestBody EmployeeRequest request
    ) {
        return ApiResponses.ok("Employee updated", employeeService.updateEmployee(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(SecurityConstants.ADMIN_ONLY)
    @Operation(summary = "Delete employee")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable @Positive Long id) {
        employeeService.deleteEmployee(id);
        return ApiResponses.ok("Employee deleted");
    }

    @PutMapping("/{id}/machine-access")
    @PreAuthorize(SecurityConstants.ADMIN_ONLY)
    @Operation(summary = "Update customer machine access")
    public ResponseEntity<ApiResponse<EmployeeDTO>> updateMachineAccess(
            @PathVariable @Positive Long id,
            @Valid @RequestBody MachineAccessRequest request
    ) {
        return ApiResponses.ok("Machine access updated", employeeService.updateMachineAccess(id, request));
    }
}
