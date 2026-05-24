package com.cms.service;

import com.cms.model.Machine;
import com.cms.model.MachineStatus;
import com.cms.model.Prediction;
import com.cms.model.SensorData;
import com.cms.repository.MachineRepository;
import com.cms.repository.PredictionRepository;
import com.cms.repository.SensorDataRepository;
import com.cms.security.CurrentUserService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PredictionService {

    private final SensorDataRepository sensorDataRepository;
    private final MachineRepository machineRepository;
    private final PredictionRepository predictionRepository;
    private final CurrentUserService currentUserService;

    public PredictionService(
            SensorDataRepository sensorDataRepository,
            MachineRepository machineRepository,
            PredictionRepository predictionRepository,
            CurrentUserService currentUserService
    ) {
        this.sensorDataRepository = sensorDataRepository;
        this.machineRepository = machineRepository;
        this.predictionRepository = predictionRepository;
        this.currentUserService = currentUserService;
    }

    // =====================================================
    // CORE PREDICTION ENGINE
    // =====================================================
    public void generatePrediction(Long machineId) {

        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Machine not found"));
        currentUserService.assertMachineAccess(currentUserService.currentUser(), machine);

        List<SensorData> recentData =
                sensorDataRepository.findTop10ByMachineOrderByRecordedAtDesc(machine);

        if (recentData.isEmpty()) {
            return;
        }

        // ================= AVERAGES =================
        double avgTemp = recentData.stream()
                .mapToDouble(SensorData::getTemperature)
                .average()
                .orElse(0);

        double avgVibration = recentData.stream()
                .mapToDouble(SensorData::getVibration)
                .average()
                .orElse(0);

        double avgRpm = recentData.stream()
                .mapToInt(SensorData::getRpm)
                .average()
                .orElse(0);

        // ================= STATUS =================
        MachineStatus predictedStatus = evaluateStatus(
                machine, avgTemp, avgVibration, avgRpm
        );

        // ================= CONFIDENCE =================
        double confidence = calculateConfidence(
                machine, avgTemp, avgVibration, avgRpm
        );

        // ================= SAVE =================
        Prediction prediction = new Prediction();
        prediction.setMachine(machine);
        prediction.setPredictedStatus(predictedStatus);
        prediction.setConfidence(confidence);
        prediction.setPredictedAt(LocalDateTime.now());

        predictionRepository.save(prediction);
    }

    // =====================================================
    // RULE ENGINE (SAME AS MACHINE HEALTH)
    // =====================================================
    private MachineStatus evaluateStatus(
            Machine machine,
            double avgTemp,
            double avgVibration,
            double avgRpm
    ) {

        boolean tempFail = avgTemp > machine.getTemperatureLimit();
        boolean vibFail  = avgVibration > machine.getVibrationLimit();
        boolean rpmFail  = avgRpm > machine.getRpmRated();

        if (tempFail || vibFail || rpmFail) {
            return MachineStatus.FAILURE;
        }

        boolean tempWarn = avgTemp > machine.getTemperatureLimit() * 0.85;
        boolean vibWarn  = avgVibration > machine.getVibrationLimit() * 0.85;
        boolean rpmWarn  = avgRpm > machine.getRpmRated() * 0.90;

        if (tempWarn || vibWarn || rpmWarn) {
            return MachineStatus.WARNING;
        }

        return MachineStatus.OPTIMAL;
    }

    // =====================================================
    // CONFIDENCE CALCULATION (EXPLAINABLE)
    // =====================================================
    private double calculateConfidence(
            Machine machine,
            double avgTemp,
            double avgVibration,
            double avgRpm
    ) {

        double tempScore = avgTemp / machine.getTemperatureLimit();
        double vibScore  = avgVibration / machine.getVibrationLimit();
        double rpmScore  = avgRpm / machine.getRpmRated();

        double rawScore = (tempScore + vibScore + rpmScore) / 3.0;

        // Clamp between 0 and 1
        return Math.min(Math.max(rawScore, 0.0), 1.0);
    }
}

