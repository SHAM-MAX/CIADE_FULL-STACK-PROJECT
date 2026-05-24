package com.cms.controller;

import com.cms.dto.ApiResponse;
import com.cms.dto.ApiResponses;
import com.cms.dto.MachineDTO;
import com.cms.dto.MachineRequest;
import com.cms.dto.PageResponse;
import com.cms.service.MachineService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/machines")
@Validated
public class MachineController {

    private final MachineService machineService;

    public MachineController(MachineService machineService) {
        this.machineService = machineService;
    }

    @GetMapping
    @Operation(summary = "Get paginated machines")
    public ResponseEntity<ApiResponse<PageResponse<MachineDTO>>> getAll(Pageable pageable) {
        Page<MachineDTO> page = machineService.getAllMachines(pageable);
        return ApiResponses.ok("Machines retrieved", new PageResponse<>(page));
    }

    @PostMapping
    @Operation(summary = "Create machine")
    public ResponseEntity<ApiResponse<MachineDTO>> createMachine(
            @Valid @RequestBody MachineRequest request
    ) {
        return ApiResponses.created("Machine created", machineService.createMachine(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get machine by id")
    public ResponseEntity<ApiResponse<MachineDTO>> getById(@PathVariable @Positive Long id) {
        return ApiResponses.ok("Machine retrieved", machineService.getMachineById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update machine")
    public ResponseEntity<ApiResponse<MachineDTO>> updateMachine(
            @PathVariable @Positive Long id,
            @Valid @RequestBody MachineRequest request
    ) {
        return ApiResponses.ok("Machine updated", machineService.updateMachine(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete machine")
    public ResponseEntity<ApiResponse<Void>> deleteMachine(@PathVariable @Positive Long id) {
        machineService.deleteMachine(id);
        return ApiResponses.ok("Machine deleted");
    }
}
