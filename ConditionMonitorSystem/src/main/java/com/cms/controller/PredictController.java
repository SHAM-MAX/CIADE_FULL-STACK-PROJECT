package com.cms.controller;

import com.cms.dto.ApiResponse;
import com.cms.dto.ApiResponses;
import com.cms.dto.PredictRequestDTO;
import com.cms.dto.PredictResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PredictController {

    @PostMapping("/predict")
    @Operation(summary = "Run a lightweight machine condition prediction")
    public ResponseEntity<ApiResponse<PredictResponseDTO>> predict(@Valid @RequestBody PredictRequestDTO req) {

        double temp = req.getTemp();
        double vib = req.getVibration();
        int rpm = req.getRpm();

        PredictResponseDTO response;
        if (temp > 80 || vib > 6 || rpm > 2000) {
            response = new PredictResponseDTO("CRITICAL", 14, 94.2);
        } else if (temp > 70 || vib > 5) {
            response = new PredictResponseDTO("WARNING", 9, 78.5);
        } else {
            response = new PredictResponseDTO("OPTIMAL", 1, 92.0);
        }

        return ApiResponses.ok("Prediction calculated", response);
    }
}
