package com.cms.controller;

import com.cms.dto.ApiResponse;
import com.cms.dto.ApiResponses;
import com.cms.dto.DashboardAveragesDTO;
import com.cms.dto.PredictionTrendDTO;
import com.cms.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user/dashboard")
@Validated
public class UserDashboardController {

    private final DashboardService dashboardService;

    public UserDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/averages")
    @Operation(summary = "Get user dashboard sensor averages")
    public ResponseEntity<ApiResponse<DashboardAveragesDTO>> getUserAverages() {
        return ApiResponses.ok("Dashboard averages fetched successfully", dashboardService.getSystemAverages());
    }

    @GetMapping("/prediction-trend/{machineId}")
    @Operation(summary = "Get prediction trend for a machine")
    public ResponseEntity<ApiResponse<List<PredictionTrendDTO>>> getPredictionTrend(
            @PathVariable @Positive Long machineId
    ) {
        return ApiResponses.ok("Prediction trend retrieved", dashboardService.getMachinePredictionTrend(machineId));
    }
}
