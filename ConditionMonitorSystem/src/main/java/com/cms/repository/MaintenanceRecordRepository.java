package com.cms.repository;

import com.cms.model.MaintenanceRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long> {
    Page<MaintenanceRecord> findByMachineId(Long machineId, Pageable pageable);
}
