package com.cms.controller;

import com.cms.dto.ApiResponse;
import com.cms.dto.ApiResponses;
import com.cms.dto.ReportFileDTO;
import com.cms.model.User;
import com.cms.security.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportsController {

    private final CurrentUserService currentUserService;

    public ReportsController(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @GetMapping
    @Operation(summary = "List generated report files")
    public ResponseEntity<ApiResponse<List<ReportFileDTO>>> listReports() {

        File folder = new File("reports");
        List<ReportFileDTO> files = new ArrayList<>();

        if (!folder.exists() || folder.listFiles() == null) {
            return ApiResponses.ok("Reports retrieved", files);
        }

        User user = currentUserService.currentUser();
        String tenantCode = user.getCompany() == null ? "" : user.getCompany().getCode();
        boolean superAdmin = currentUserService.isSuperAdmin(user);

        for (File file : folder.listFiles()) {
            if (!file.isFile()) {
                continue;
            }
            if (!superAdmin && !file.getName().contains("_" + tenantCode + "_")) {
                continue;
            }
            files.add(
                    new ReportFileDTO(
                            file.getName(),
                            LocalDate.now().toString()
                    )
            );
        }

        return ApiResponses.ok("Reports retrieved", files);
    }
}
