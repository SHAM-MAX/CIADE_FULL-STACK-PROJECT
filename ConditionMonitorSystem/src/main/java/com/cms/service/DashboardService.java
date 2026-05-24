package com.cms.service;

import com.cms.dto.*;
import com.cms.model.MachineStatus;
import com.cms.model.Prediction;
import com.cms.repository.MachineRepository;
import com.cms.repository.PredictionRepository;
import com.cms.repository.SensorDataRepository;
import com.cms.security.CurrentUserService;
import com.cms.model.User;
import org.springframework.security.access.AccessDeniedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private final PredictionRepository predictionRepository;
    private final SensorDataRepository sensorDataRepository;
    private final CurrentUserService currentUserService;
    private final MachineRepository machineRepository;

    public DashboardService(
            PredictionRepository predictionRepository,
            SensorDataRepository sensorDataRepository,
            CurrentUserService currentUserService,
            MachineRepository machineRepository
    ) {
        this.predictionRepository = predictionRepository;
        this.sensorDataRepository = sensorDataRepository;
        this.currentUserService = currentUserService;
        this.machineRepository = machineRepository;
    }

    // =====================================================
    // HEALTH DISTRIBUTION (AUTHORIZED READ)
    // =====================================================
    public List<HealthDistributionDTO> getHealthDistribution() {
        try {
            List<Prediction> latest = latestPredictionsForCurrentTenant();

            Map<MachineStatus, Long> grouped = latest.stream()
                    .filter(prediction -> prediction.getPredictedStatus() != null)
                    .collect(Collectors.groupingBy(
                            Prediction::getPredictedStatus,
                            Collectors.counting()
                    ));

            return Arrays.stream(MachineStatus.values())
                    .map(status -> new HealthDistributionDTO(
                            status.name(),
                            safeLong(grouped.get(status))
                    ))
                    .toList();
        } catch (RuntimeException ex) {
            log.warn("Dashboard health distribution aggregation failed; returning zero counts", ex);
            return Arrays.stream(MachineStatus.values())
                    .map(status -> new HealthDistributionDTO(status.name(), 0L))
                    .toList();
        }
    }

    // =====================================================
    // SYSTEM AVERAGES (AUTHORIZED READ)
    // =====================================================
    public DashboardAveragesDTO getSystemAverages() {
        try {
            User user = currentUserService.currentUser();
            Object[] result = normalizeTuple(currentUserService.isSuperAdmin(user)
                    ? sensorDataRepository.findSystemAverages()
                    : sensorDataRepository.findSystemAveragesByCompanyId(currentUserService.requiredCompanyId(user)));

            double avgTemp = numberAt(result, 0);
            double avgVib = numberAt(result, 1);

            return new DashboardAveragesDTO(avgTemp, avgVib);
        } catch (RuntimeException ex) {
            log.warn("Dashboard system averages aggregation failed; returning zero averages", ex);
            return new DashboardAveragesDTO(0.0, 0.0);
        }
    }

    // =====================================================
    // INDUSTRY BENCHMARK (ADMIN)
    // =====================================================
    public IndustryBenchmarkDTO getIndustryBenchmark() {
        try {
            DashboardAveragesDTO averages = getSystemAverages();

            double industryTemp = 70.0;
            double industryVib  = 4.5;

            String status =
                    (averages.getAvgTemperature() > industryTemp ||
                     averages.getAvgVibration() > industryVib)
                            ? "ABOVE_BENCHMARK"
                            : "WITHIN_BENCHMARK";

            return new IndustryBenchmarkDTO(
                    averages.getAvgTemperature(),
                    averages.getAvgVibration(),
                    industryTemp,
                    industryVib,
                    status
            );
        } catch (RuntimeException ex) {
            log.warn("Dashboard industry benchmark aggregation failed; returning zero benchmark comparison", ex);
            return new IndustryBenchmarkDTO(0.0, 0.0, 70.0, 4.5, "WITHIN_BENCHMARK");
        }
    }

    // =====================================================
    // PREDICTION TREND (SYSTEM-WIDE)
    // =====================================================
    public List<PredictionTrendDTO> getSystemPredictionTrend() {
        try {
            return safeList(predictionRepository.findRecentPredictionTrend());
        } catch (RuntimeException ex) {
            log.warn("Dashboard system prediction trend aggregation failed; returning empty trend", ex);
            return List.of();
        }
    }

    // =====================================================
    // PREDICTION TREND (PER MACHINE)
    // =====================================================
    public List<PredictionTrendDTO> getMachinePredictionTrend(Long machineId) {
        try {
            currentUserService.assertMachineAccess(
                    currentUserService.currentUser(),
                    machineRepository.findById(machineId)
                            .orElseThrow(() -> new com.cms.exception.ResourceNotFoundException("Machine not found"))
            );
    	    return safeList(predictionRepository.findPredictionTrendByMachine(machineId));
        } catch (RuntimeException ex) {
            if (ex instanceof AccessDeniedException || ex instanceof com.cms.exception.ResourceNotFoundException) {
                throw ex;
            }
            log.warn("Dashboard machine prediction trend aggregation failed machineId={}; returning empty trend", machineId, ex);
            return List.of();
        }
    }

    // =====================================================
    // PREDICTION PERCENTAGES (ADMIN ANALYTICS)
    // =====================================================
    public List<PredictionPercentageDTO> getPredictionPercentages() {
        try {
            List<Object[]> rows =
                    safeList(predictionRepository.findPredictionPercentages());

            long total =
                    rows.stream()
                            .map(this::normalizeTuple)
                            .mapToLong(r -> safeCountAt(r, 1))
                            .sum();

            return rows.stream()
                    .map(this::normalizeTuple)
                    .filter(r -> r.length > 0 && r[0] != null)
                    .map(r -> new PredictionPercentageDTO(
                            r[0].toString(),
                            total == 0
                                    ? 0.0
                                    : (safeDoubleAt(r, 1) * 100.0) / total
                    ))
                    .toList();
        } catch (RuntimeException ex) {
            log.warn("Dashboard prediction percentage aggregation failed; returning empty percentages", ex);
            return List.of();
        }
    }

    // =====================================================
    // SYSTEM UPTIME (PREDICTION-BASED)
    // =====================================================
    public DashboardUptimeDTO getSystemUptime() {
        try {
            List<Prediction> latest = latestPredictionsForCurrentTenant();

            long totalMachines = latest.size();

            long failedMachines = latest.stream()
                    .filter(p -> p.getPredictedStatus() == MachineStatus.FAILURE)
                    .count();

            double uptimePercentage =
                    totalMachines == 0
                            ? 0.0
                            : ((double) (totalMachines - failedMachines) / totalMachines) * 100.0;

            return new DashboardUptimeDTO(
                    uptimePercentage,
                    totalMachines,
                    failedMachines
            );
        } catch (RuntimeException ex) {
            log.warn("Dashboard uptime aggregation failed; returning zero uptime", ex);
            return new DashboardUptimeDTO(0.0, 0L, 0L);
        }
    }

    private Object[] normalizeTuple(Object[] values) {
        if (values == null) {
            return new Object[0];
        }
        if (values.length == 1 && values[0] instanceof Object[] nested) {
            return nested;
        }
        return values;
    }

    private double numberAt(Object[] values, int index) {
        return safeDoubleAt(normalizeTuple(values), index);
    }

    private double safeDoubleAt(Object[] values, int index) {
        if (values == null || values.length <= index || !(values[index] instanceof Number number)) {
            return 0.0;
        }
        double value = number.doubleValue();
        return Double.isFinite(value) ? value : 0.0;
    }

    private long safeCountAt(Object[] values, int index) {
        if (values == null || values.length <= index || !(values[index] instanceof Number number)) {
            return 0L;
        }
        return Math.max(0L, number.longValue());
    }

    private long safeLong(Long value) {
        return value == null ? 0L : Math.max(0L, value);
    }

    private <T> List<T> safeList(List<T> values) {
        return values == null ? List.of() : values;
    }

    private List<Prediction> latestPredictionsForCurrentTenant() {
        User user = currentUserService.currentUser();
        if (currentUserService.isSuperAdmin(user)) {
            return safeList(predictionRepository.findLatestPredictionsPerMachine());
        }
        Long companyId = currentUserService.requiredCompanyId(user);
        if (currentUserService.hasCustomerMachineAssignments(user)) {
            return safeList(predictionRepository.findLatestPredictionsPerAuthorizedMachine(user.getId(), companyId));
        }
        return safeList(predictionRepository.findLatestPredictionsPerMachineByCompanyId(companyId));
    }
}

