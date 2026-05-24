package com.cms.controller;

import com.cms.dto.ApiResponse;
import com.cms.dto.ApiResponses;
import com.cms.dto.DashboardAveragesDTO;
import com.cms.dto.DashboardSummaryDTO;
import com.cms.dto.DashboardUptimeDTO;
import com.cms.dto.HealthDistributionDTO;
import com.cms.dto.IndustryBenchmarkDTO;
import com.cms.security.SecurityConstants;
import com.cms.service.AdminService;
import com.cms.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final AdminService adminService;
    private final DashboardService dashboardService;

    public AdminDashboardController(
            AdminService adminService,
            DashboardService dashboardService
    ) {
        this.adminService = adminService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get admin dashboard summary")
    public ResponseEntity<ApiResponse<DashboardSummaryDTO>> summary() {
        return ApiResponses.ok("Dashboard summary retrieved", adminService.getSummary());
    }

    @GetMapping("/health-distribution")
    @Operation(summary = "Get machine health distribution")
    public ResponseEntity<ApiResponse<List<HealthDistributionDTO>>> healthDistribution() {
        return ApiResponses.ok("Health distribution retrieved", dashboardService.getHealthDistribution());
    }

    @GetMapping("/averages")
    @Operation(summary = "Get dashboard sensor averages")
    public ResponseEntity<ApiResponse<DashboardAveragesDTO>> getAverages() {
        return ApiResponses.ok("Dashboard averages fetched successfully", dashboardService.getSystemAverages());
    }

    @GetMapping("/industry-benchmark")
    @PreAuthorize(SecurityConstants.ADMIN_ENGINEER_OPERATOR)
    @Operation(summary = "Get industry benchmark metrics")
    public ResponseEntity<ApiResponse<IndustryBenchmarkDTO>> industryBenchmark() {
        return ApiResponses.ok("Industry benchmark retrieved", dashboardService.getIndustryBenchmark());
    }

    @GetMapping("/uptime")
    @Operation(summary = "Get system uptime metrics")
    public ResponseEntity<ApiResponse<DashboardUptimeDTO>> getSystemUptime() {
        return ApiResponses.ok("System uptime retrieved", dashboardService.getSystemUptime());
    }
}
