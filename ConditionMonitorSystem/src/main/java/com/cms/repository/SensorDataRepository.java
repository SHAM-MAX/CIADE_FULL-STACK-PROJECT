package com.cms.repository;

import com.cms.model.Machine;
import com.cms.model.SensorData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    // =====================================================
    // RECENT SENSOR DATA (Prediction Engine)
    // =====================================================
    List<SensorData> findTop10ByMachineOrderByRecordedAtDesc(Machine machine);

    Page<SensorData> findByMachineId(Long machineId, Pageable pageable);

    // =====================================================
    // SYSTEM AVERAGES (Admin + User dashboards)
    // =====================================================
    @Query("""
        SELECT 
            COALESCE(AVG(s.temperature), 0),
            COALESCE(AVG(s.vibration), 0)
        FROM SensorData s
    """)
    Object[] findSystemAverages();

    @Query("""
        SELECT 
            COALESCE(AVG(s.temperature), 0),
            COALESCE(AVG(s.vibration), 0)
        FROM SensorData s
        WHERE s.machine.company.id = :companyId
    """)
    Object[] findSystemAveragesByCompanyId(@Param("companyId") Long companyId);

    // =====================================================
    // MACHINE AVERAGES BETWEEN DATES (Trends & Reports)
    // =====================================================
    @Query("""
        SELECT 
            COALESCE(AVG(s.temperature), 0),
            COALESCE(AVG(s.vibration), 0)
        FROM SensorData s
        WHERE s.machine.id = :machineId
          AND s.recordedAt BETWEEN :start AND :end
    """)
    Object[] findMachineAveragesBetweenDates(
            @Param("machineId") Long machineId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
        SELECT
            COALESCE(AVG(s.temperature), 0),
            COALESCE(AVG(s.vibration), 0),
            COALESCE(AVG(s.rpm), 0)
        FROM SensorData s
        WHERE s.machine.id = :machineId
    """)
    Object[] findMachineAverages(@Param("machineId") Long machineId);

    // =====================================================
    // FULL HISTORY (Charts / Trends / Uptime Math)
    // =====================================================
    List<SensorData> findByMachineOrderByRecordedAtAsc(Machine machine);
}

