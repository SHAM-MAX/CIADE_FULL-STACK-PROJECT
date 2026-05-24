package com.cms.service;

import com.cms.model.Alert;
import com.cms.model.Company;
import com.cms.model.Machine;
import com.cms.model.Prediction;
import com.cms.repository.AlertRepository;
import com.cms.repository.CompanyRepository;
import com.cms.repository.MachineRepository;
import com.cms.repository.PredictionRepository;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduledReportService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledReportService.class);

    private final PredictionRepository predictionRepository;
    private final AlertRepository alertRepository;
    private final MachineRepository machineRepository;
    private final CompanyRepository companyRepository;

    public ScheduledReportService(
            PredictionRepository predictionRepository,
            AlertRepository alertRepository,
            MachineRepository machineRepository,
            CompanyRepository companyRepository
    ) {
        this.predictionRepository = predictionRepository;
        this.alertRepository = alertRepository;
        this.machineRepository = machineRepository;
        this.companyRepository = companyRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional(readOnly = true)
    public void generateStartupReports() {
        generateTenantReportSet();
    }

    @Scheduled(cron = "${app.reports.schedule-cron:0 * * * * ?}")
    public void generateDailyPredictionReport() {
        log.debug("Scheduled prediction report started at={}", LocalDateTime.now());

        List<Prediction> predictions = predictionRepository.findByOrderByPredictedAtDesc();

        if (predictions.isEmpty()) {
            log.info("Scheduled prediction report skipped reason=no_predictions");
            return;
        }

        File reportsDir = new File("reports");
        if (!reportsDir.exists() && !reportsDir.mkdirs()) {
            log.warn("Scheduled prediction report skipped reason=reports_directory_unavailable");
            return;
        }

        String fileName = "reports/predictions_" + LocalDate.now() + ".csv";

        try (FileWriter writer = new FileWriter(fileName)) {
            writer.append("Prediction ID,Machine ID,Status,Confidence,Predicted At\n");

            for (Prediction p : predictions) {
                writer.append(p.getId() + ",")
                      .append(p.getMachine().getId() + ",")
                      .append(p.getPredictedStatus().name() + ",")
                      .append(p.getConfidence() + ",")
                      .append(p.getPredictedAt().toString())
                      .append("\n");
            }

            log.info("Scheduled prediction report generated file={}", fileName);
        } catch (Exception ex) {
            log.error("Scheduled prediction report failed reason={}", ex.getClass().getSimpleName());
        }
    }

    private void generateTenantReportSet() {
        List<Company> companies = companyRepository.findAll()
                .stream()
                .filter(Company::isActive)
                .toList();
        if (companies.isEmpty()) {
            return;
        }
        File reportsDir = new File("reports");
        if (!reportsDir.exists() && !reportsDir.mkdirs()) {
            log.warn("Startup reports skipped reason=reports_directory_unavailable");
            return;
        }

        for (Company company : companies) {
            generatePredictionReport(company);
            generateAlertReport(company);
            generateMachineHealthReport(company);
        }
    }

    private void generatePredictionReport(Company company) {
        List<Prediction> predictions = predictionRepository
                .findByMachineCompanyIdOrderByPredictedAtDesc(company.getId());
        if (predictions.isEmpty()) {
            return;
        }

        String fileName = tenantReportName("prediction_summary", company);
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.append("Prediction ID,Machine Code,Machine Name,Predicted Status,Confidence,Predicted At\n");
            for (Prediction prediction : predictions) {
                Machine machine = prediction.getMachine();
                writer.append(String.valueOf(prediction.getId())).append(",")
                        .append(machine.getCode()).append(",")
                        .append(csv(machine.getName())).append(",")
                        .append(prediction.getPredictedStatus().name()).append(",")
                        .append(String.valueOf(prediction.getConfidence())).append(",")
                        .append(prediction.getPredictedAt().toString()).append("\n");
            }
        } catch (Exception ex) {
            log.warn("Startup prediction report failed company={} reason={}", company.getCode(), ex.getClass().getSimpleName());
        }
    }

    private void generateAlertReport(Company company) {
        List<Alert> alerts = alertRepository.findByMachineCompanyIdOrderByTriggeredAtDesc(company.getId());
        if (alerts.isEmpty()) {
            return;
        }

        String fileName = tenantReportName("alert_summary", company);
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.append("Alert ID,Machine Code,Severity,Status,Message,Triggered At,Resolved At\n");
            for (Alert alert : alerts) {
                writer.append(String.valueOf(alert.getId())).append(",")
                        .append(alert.getMachine().getCode()).append(",")
                        .append(alert.getSeverity().name()).append(",")
                        .append(alert.getStatus().name()).append(",")
                        .append(csv(alert.getMessage())).append(",")
                        .append(alert.getTriggeredAt().toString()).append(",")
                        .append(alert.getResolvedAt() == null ? "" : alert.getResolvedAt().toString()).append("\n");
            }
        } catch (Exception ex) {
            log.warn("Startup alert report failed company={} reason={}", company.getCode(), ex.getClass().getSimpleName());
        }
    }

    private void generateMachineHealthReport(Company company) {
        List<Machine> machines = machineRepository.findByCompanyId(company.getId());
        if (machines.isEmpty()) {
            return;
        }

        String fileName = tenantReportName("machine_health", company);
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.append("Machine Code,Machine Name,Location,Status,RPM Rated,Temperature Limit,Vibration Limit,Last Updated\n");
            for (Machine machine : machines) {
                writer.append(machine.getCode()).append(",")
                        .append(csv(machine.getName())).append(",")
                        .append(csv(machine.getLocation())).append(",")
                        .append(machine.getStatus().name()).append(",")
                        .append(String.valueOf(machine.getRpmRated())).append(",")
                        .append(String.valueOf(machine.getTemperatureLimit())).append(",")
                        .append(String.valueOf(machine.getVibrationLimit())).append(",")
                        .append(machine.getLastUpdated().toString()).append("\n");
            }
        } catch (Exception ex) {
            log.warn("Startup machine health report failed company={} reason={}", company.getCode(), ex.getClass().getSimpleName());
        }
    }

    private String tenantReportName(String type, Company company) {
        return "reports/" + type + "_" + company.getCode() + "_" + LocalDate.now() + ".csv";
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
