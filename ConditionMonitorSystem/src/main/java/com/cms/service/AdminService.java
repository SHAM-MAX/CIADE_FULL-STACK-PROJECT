package com.cms.service;

import com.cms.dto.DashboardSummaryDTO;
import com.cms.model.Machine;
import com.cms.model.MachineStatus;
import com.cms.model.Prediction;
import com.cms.repository.MachineRepository;
import com.cms.repository.PredictionRepository;
import com.cms.security.CurrentUserService;
import com.cms.model.User;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class AdminService {

    private final MachineRepository machineRepository;
    private final PredictionRepository predictionRepository;
    private final CurrentUserService currentUserService;

    public AdminService(
            MachineRepository machineRepository,
            PredictionRepository predictionRepository,
            CurrentUserService currentUserService
    ) {
        this.machineRepository = machineRepository;
        this.predictionRepository = predictionRepository;
        this.currentUserService = currentUserService;
    }

    // ================= DASHBOARD SUMMARY =================
    public DashboardSummaryDTO getSummary() {

        User user = currentUserService.currentUser();
        List<Machine> machines = currentUserService.isSuperAdmin(user)
                ? machineRepository.findAll()
                : machineRepository.findByCompanyId(currentUserService.requiredCompanyId(user));

        long total = machines.size();
        long optimal = machines.stream()
                .filter(m -> m.getStatus() == MachineStatus.OPTIMAL)
                .count();

        long warning = machines.stream()
                .filter(m -> m.getStatus() == MachineStatus.WARNING)
                .count();

        long failure = machines.stream()
                .filter(m -> m.getStatus() == MachineStatus.FAILURE)
                .count();

        return new DashboardSummaryDTO(
                total,
                optimal,
                warning,
                failure
        );
    }

    // ================= RECENT PREDICTIONS =================
    public List<Prediction> getRecentPredictions() {
        User user = currentUserService.currentUser();
        List<Prediction> predictions = currentUserService.isSuperAdmin(user)
                ? predictionRepository.findAll()
                : predictionRepository.findByMachineCompanyIdOrderByPredictedAtDesc(currentUserService.requiredCompanyId(user));
        return predictions
                .stream()
                .sorted(Comparator.comparing(Prediction::getPredictedAt).reversed())
                .limit(10)
                .toList();
    }
}

