package com.cms.repository;

import com.cms.model.Machine;
import com.cms.model.MachineStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MachineRepository extends JpaRepository<Machine, Long> {

    // =====================================================
    // BASIC CHECKS
    // =====================================================
    boolean existsByCode(String code);

    Optional<Machine> findByCode(String code);

    boolean existsByCodeAndCompanyId(String code, Long companyId);

    Page<Machine> findByCompanyId(Long companyId, org.springframework.data.domain.Pageable pageable);

    Optional<Machine> findByIdAndCompanyId(Long id, Long companyId);

    List<Machine> findByCompanyId(Long companyId);

    @Query("""
        SELECT m FROM User u
        JOIN u.authorizedMachines m
        WHERE u.id = :userId
          AND m.company.id = :companyId
    """)
    Page<Machine> findAuthorizedByUserIdAndCompanyId(
            @Param("userId") Long userId,
            @Param("companyId") Long companyId,
            org.springframework.data.domain.Pageable pageable
    );

    @Query("""
        SELECT m FROM User u
        JOIN u.authorizedMachines m
        WHERE u.id = :userId
          AND m.company.id = :companyId
    """)
    List<Machine> findAuthorizedByUserIdAndCompanyId(
            @Param("userId") Long userId,
            @Param("companyId") Long companyId
    );

    @Query("""
        SELECT COUNT(m) FROM User u
        JOIN u.authorizedMachines m
        WHERE u.id = :userId
    """)
    long countAuthorizedByUserId(@Param("userId") Long userId);

    @Query("""
        SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END
        FROM User u
        JOIN u.authorizedMachines m
        WHERE u.id = :userId
          AND m.id = :machineId
    """)
    boolean existsAuthorizedMachine(
            @Param("userId") Long userId,
            @Param("machineId") Long machineId
    );

    // =====================================================
    // STATUS COUNTS (Dashboards)
    // =====================================================
    long countByStatus(MachineStatus status);

    // =====================================================
    // UPTIME / DOWNTIME FOUNDATIONS
    // =====================================================

    // Machines currently in a specific status since a time
    List<Machine> findByStatusAndStatusSinceBefore(
            MachineStatus status,
            LocalDateTime time
    );

    // Machines currently DOWN (WARNING or FAILURE)
    @Query("""
        SELECT m FROM Machine m
        WHERE m.status IN (:statuses)
    """)
    List<Machine> findMachinesByStatuses(
            @Param("statuses") List<MachineStatus> statuses
    );

    // Machines updated recently (health freshness)
    List<Machine> findByLastUpdatedAfter(LocalDateTime time);

    // =====================================================
    // FUTURE: HISTORICAL ANALYTICS SUPPORT
    // =====================================================
    @Query("""
        SELECT COUNT(m)
        FROM Machine m
        WHERE m.status = :status
          AND m.statusSince <= :time
    """)
    long countMachinesInStatusBefore(
            @Param("status") MachineStatus status,
            @Param("time") LocalDateTime time
    );
}

