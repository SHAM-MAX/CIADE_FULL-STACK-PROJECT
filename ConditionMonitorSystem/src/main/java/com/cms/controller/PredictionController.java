package com.cms.controller;

import com.cms.dto.ApiResponse;
import com.cms.dto.ApiResponses;
import com.cms.dto.PredictionResponse;
import com.cms.exception.ResourceNotFoundException;
import com.cms.mapper.PredictionMapper;
import com.cms.model.Machine;
import com.cms.repository.MachineRepository;
import com.cms.repository.PredictionRepository;
import com.cms.service.PredictionService;
import com.cms.security.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/predictions")
@Validated
public class PredictionController {

    private final PredictionRepository predictionRepository;
    private final MachineRepository machineRepository;
    private final PredictionService predictionService;
    private final PredictionMapper predictionMapper;
    private final CurrentUserService currentUserService;

    public PredictionController(
            PredictionRepository predictionRepository,
            MachineRepository machineRepository,
            PredictionService predictionService,
            PredictionMapper predictionMapper,
            CurrentUserService currentUserService
    ) {
        this.predictionRepository = predictionRepository;
        this.machineRepository = machineRepository;
        this.predictionService = predictionService;
        this.predictionMapper = predictionMapper;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/machine/{machineId}")
    @Operation(summary = "Get predictions for a machine")
    public ResponseEntity<ApiResponse<List<PredictionResponse>>> getPredictionsForMachine(
            @PathVariable @Positive Long machineId
    ) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new ResourceNotFoundException("Machine not found"));
        currentUserService.assertMachineAccess(currentUserService.currentUser(), machine);

        List<PredictionResponse> predictions = predictionRepository
                .findByMachineIdOrderByPredictedAtDesc(machineId)
                .stream()
                .map(predictionMapper::toDto)
                .toList();

        return ApiResponses.ok("Predictions retrieved", predictions);
    }

    @PostMapping("/machine/{machineId}/generate")
    @Operation(summary = "Generate a prediction for a machine")
    public ResponseEntity<ApiResponse<Void>> generatePrediction(
            @PathVariable @Positive Long machineId
    ) {
        predictionService.generatePrediction(machineId);
        return ApiResponses.ok("Prediction generated");
    }
}
