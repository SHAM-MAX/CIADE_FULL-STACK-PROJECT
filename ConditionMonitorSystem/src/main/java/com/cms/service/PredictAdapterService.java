package com.cms.service;

import com.cms.dto.PredictRequestDTO;
import com.cms.dto.PredictResponseDTO;
import org.springframework.stereotype.Service;

@Service
public class PredictAdapterService {

    public PredictResponseDTO analyze(PredictRequestDTO req) {

        double temp = req.getTemp();
        double vib = req.getVibration();
        int rpm = req.getRpm();

        String status;
        double confidence;
        int rul;

        if (temp > 75 || vib > 5.5 || rpm > 1800) {
            status = "CRITICAL";
            confidence = 94.2;
            rul = 14;
        } else if (temp > 65 || vib > 4.5 || rpm > 1600) {
            status = "WARNING";
            confidence = 78.5;
            rul = 45;
        } else {
            status = "NORMAL";
            confidence = 92.0;
            rul = 180;
        }

        return new PredictResponseDTO(status, rul, confidence);
    }
}

