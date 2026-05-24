package com.cms.repository;

import com.cms.model.Alert;
import com.cms.model.AlertStatus;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    Page<Alert> findByMachineId(Long machineId, Pageable pageable);
    long countByMachineIdAndStatus(Long machineId, AlertStatus status);
    List<Alert> findByMachineCompanyIdOrderByTriggeredAtDesc(Long companyId);
    List<Alert> findByOrderByTriggeredAtDesc();
}
