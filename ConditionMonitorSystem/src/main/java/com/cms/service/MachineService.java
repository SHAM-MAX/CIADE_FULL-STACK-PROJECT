package com.cms.service;

import com.cms.dto.MachineAnalyticsResponse;
import com.cms.dto.MachineDTO;
import com.cms.dto.MachineRequest;
import com.cms.exception.ResourceNotFoundException;
import com.cms.mapper.MachineMapper;
import com.cms.model.AlertStatus;
import com.cms.model.Machine;
import com.cms.repository.AlertRepository;
import com.cms.repository.MachineRepository;
import com.cms.repository.SensorDataRepository;
import com.cms.security.CurrentUserService;
import com.cms.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MachineService {

    private static final Logger log = LoggerFactory.getLogger(MachineService.class);

    private final MachineRepository machineRepository;
    private final MachineMapper machineMapper;
    private final SensorDataRepository sensorDataRepository;
    private final AlertRepository alertRepository;
    private final CurrentUserService currentUserService;

    public MachineService(
            MachineRepository machineRepository,
            MachineMapper machineMapper,
            SensorDataRepository sensorDataRepository,
            AlertRepository alertRepository,
            CurrentUserService currentUserService
    ) {
        this.machineRepository = machineRepository;
        this.machineMapper = machineMapper;
        this.sensorDataRepository = sensorDataRepository;
        this.alertRepository = alertRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public Page<MachineDTO> getAllMachines(Pageable pageable) {
        User user = currentUserService.currentUser();
        Page<Machine> page;
        if (currentUserService.isSuperAdmin(user)) {
            page = machineRepository.findAll(pageable);
        } else if (currentUserService.hasCustomerMachineAssignments(user)) {
            page = machineRepository.findAuthorizedByUserIdAndCompanyId(
                    user.getId(),
                    currentUserService.requiredCompanyId(user),
                    pageable
            );
        } else {
            page = machineRepository.findByCompanyId(currentUserService.requiredCompanyId(user), pageable);
        }
        return page.map(machineMapper::toDto);
    }

    @Transactional(readOnly = true)
    public MachineDTO getMachineById(Long id) {
        return machineMapper.toDto(findMachine(id));
    }

    public MachineDTO createMachine(MachineRequest request) {
        User user = currentUserService.currentUser();
        Long companyId = currentUserService.requiredCompanyId(user);
        if (machineRepository.existsByCodeAndCompanyId(request.getCode(), companyId)) {
            throw new IllegalArgumentException("Machine code already exists");
        }
        Machine machine = machineMapper.toEntity(request);
        machine.setCompany(user.getCompany());
        Machine saved = machineRepository.save(machine);
        log.info("Created machine id={} code={}", saved.getId(), saved.getCode());
        return machineMapper.toDto(saved);
    }

    public MachineDTO updateMachine(Long id, MachineRequest request) {
        Machine existing = findMachine(id);
        machineMapper.updateEntity(request, existing);
        existing.touch();
        Machine saved = machineRepository.save(existing);
        log.info("Updated machine id={}", id);
        return machineMapper.toDto(saved);
    }

    public void deleteMachine(Long id) {
        Machine machine = findMachine(id);
        machineRepository.delete(machine);
        log.info("Deleted machine id={}", id);
    }

    @Transactional(readOnly = true)
    public MachineAnalyticsResponse getHealthAnalytics(Long id) {
        Machine machine = findMachine(id);
        Object[] averages = sensorDataRepository.findMachineAverages(id);

        double avgTemperature = numberAt(averages, 0);
        double avgVibration = numberAt(averages, 1);
        double avgRpm = numberAt(averages, 2);
        double healthScore = 100 - (((score(avgTemperature, machine.getTemperatureLimit())
                + score(avgVibration, machine.getVibrationLimit())
                + score(avgRpm, machine.getRpmRated())) / 3) * 100);

        MachineAnalyticsResponse response = new MachineAnalyticsResponse();
        response.setMachineId(machine.getId());
        response.setMachineCode(machine.getCode());
        response.setStatus(machine.getStatus());
        response.setAverageTemperature(avgTemperature);
        response.setAverageVibration(avgVibration);
        response.setAverageRpm(avgRpm);
        response.setHealthScore(Math.round(Math.max(0, healthScore) * 100.0) / 100.0);
        response.setOpenAlerts(alertRepository.countByMachineIdAndStatus(id, AlertStatus.OPEN));
        return response;
    }

    public Machine findMachine(Long id) {
        User user = currentUserService.currentUser();
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Machine not found"));
        currentUserService.assertMachineAccess(user, machine);
        return machine;
    }

    private double numberAt(Object[] values, int index) {
        if (values == null || values.length <= index || values[index] == null) {
            return 0;
        }
        return ((Number) values[index]).doubleValue();
    }

    private double score(double current, double limit) {
        if (limit <= 0) {
            return 1;
        }
        return Math.min(current / limit, 1.5);
    }
}
