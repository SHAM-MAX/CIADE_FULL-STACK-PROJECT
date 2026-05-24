package com.cms.controller;

import com.cms.model.Prediction;
import com.cms.repository.PredictionRepository;
import com.cms.security.SecurityConstants;
import com.cms.security.CurrentUserService;
import com.cms.model.User;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Positive;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
@Validated
public class ReportController {

    private final PredictionRepository predictionRepository;
    private final CurrentUserService currentUserService;

    public ReportController(PredictionRepository predictionRepository, CurrentUserService currentUserService) {
        this.predictionRepository = predictionRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/predictions")
    @PreAuthorize(SecurityConstants.ADMIN_ENGINEER)
    @Operation(summary = "Export predictions as CSV")
    public ResponseEntity<byte[]> exportPredictionsCsv(
            @RequestParam(required = false) @Positive Long machineId
    ) {

        User user = currentUserService.currentUser();
        List<Prediction> predictions = (machineId != null)
                ? predictionRepository.findByMachineIdOrderByPredictedAtDesc(machineId)
                : currentUserService.isSuperAdmin(user)
                        ? predictionRepository.findAll().stream()
                                .sorted((a, b) -> b.getPredictedAt().compareTo(a.getPredictedAt()))
                                .toList()
                        : predictionRepository.findByMachineCompanyIdOrderByPredictedAtDesc(currentUserService.requiredCompanyId(user));

        if (!currentUserService.isSuperAdmin(user)) {
            predictions = predictions.stream()
                    .filter(p -> p.getMachine() != null
                            && p.getMachine().getCompany() != null
                            && p.getMachine().getCompany().getId().equals(currentUserService.requiredCompanyId(user)))
                    .toList();
        }

        StringBuilder csv = new StringBuilder();
        csv.append("Prediction ID,Machine Code,Status,Confidence,Predicted At\n");

        for (Prediction p : predictions) {
            csv.append(p.getId()).append(",")
                    .append(p.getMachine().getCode()).append(",")
                    .append(p.getPredictedStatus().name()).append(",")
                    .append(p.getConfidence()).append(",")
                    .append(p.getPredictedAt()).append("\n");
        }

        String fileName = "predictions_" + LocalDateTime.now().toLocalDate() + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }
}
