package com.cms.controller;

import com.cms.dto.ApiResponse;
import com.cms.dto.ApiResponses;
import com.cms.dto.DashboardSummaryDTO;
import com.cms.dto.PredictionResponse;
import com.cms.mapper.PredictionMapper;
import com.cms.security.SecurityConstants;
import com.cms.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final PredictionMapper predictionMapper;

    public AdminController(AdminService adminService, PredictionMapper predictionMapper) {
        this.adminService = adminService;
        this.predictionMapper = predictionMapper;
    }

    @GetMapping("/summary")
    @PreAuthorize(SecurityConstants.ADMIN_ONLY)
    @Operation(summary = "Get admin dashboard summary")
    public ResponseEntity<ApiResponse<DashboardSummaryDTO>> summary() {
        return ApiResponses.ok("Admin summary retrieved", adminService.getSummary());
    }

    @GetMapping("/recent-predictions")
    @PreAuthorize(SecurityConstants.ADMIN_ONLY)
    @Operation(summary = "Get recent prediction summaries")
    public ResponseEntity<ApiResponse<List<PredictionResponse>>> recentPredictions() {
        List<PredictionResponse> predictions = adminService.getRecentPredictions()
                .stream()
                .map(predictionMapper::toDto)
                .toList();
        return ApiResponses.ok("Recent predictions retrieved", predictions);
    }
}
