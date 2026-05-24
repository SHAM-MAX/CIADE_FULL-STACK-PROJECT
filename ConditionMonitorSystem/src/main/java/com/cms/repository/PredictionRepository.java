package com.cms.repository;

import com.cms.dto.PredictionTrendDTO;
import com.cms.model.Prediction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    List<Prediction> findByMachineIdOrderByPredictedAtDesc(Long machineId);
    Page<Prediction> findByMachineId(Long machineId, Pageable pageable);

    @Query("""
        SELECT p FROM Prediction p
        WHERE p.predictedAt = (
            SELECT MAX(p2.predictedAt)
            FROM Prediction p2
            WHERE p2.machine = p.machine
        )
    """)
    List<Prediction> findLatestPredictionsPerMachine();

    @Query("""
        SELECT p FROM Prediction p
        WHERE p.machine.company.id = :companyId
          AND p.predictedAt = (
            SELECT MAX(p2.predictedAt)
            FROM Prediction p2
            WHERE p2.machine = p.machine
        )
    """)
    List<Prediction> findLatestPredictionsPerMachineByCompanyId(@Param("companyId") Long companyId);

    @Query("""
        SELECT p FROM Prediction p
        WHERE p.machine.id IN (
            SELECT m.id FROM User u
            JOIN u.authorizedMachines m
            WHERE u.id = :userId
              AND m.company.id = :companyId
        )
          AND p.predictedAt = (
            SELECT MAX(p2.predictedAt)
            FROM Prediction p2
            WHERE p2.machine = p.machine
        )
    """)
    List<Prediction> findLatestPredictionsPerAuthorizedMachine(
            @Param("userId") Long userId,
            @Param("companyId") Long companyId
    );

    @Query("""
        SELECT new com.cms.dto.PredictionTrendDTO(
            p.predictedAt,
            p.predictedStatus,
            p.confidence
        )
        FROM Prediction p
        ORDER BY p.predictedAt DESC
    """)
    List<PredictionTrendDTO> findRecentPredictionTrend();

    @Query("""
        SELECT new com.cms.dto.PredictionTrendDTO(
            p.predictedAt,
            p.predictedStatus,
            p.confidence
        )
        FROM Prediction p
        WHERE p.machine.id = :machineId
        ORDER BY p.predictedAt DESC
    """)
    List<PredictionTrendDTO> findPredictionTrendByMachine(
            @Param("machineId") Long machineId
    );

    @Query("""
        SELECT p.predictedStatus, COUNT(p)
        FROM Prediction p
        GROUP BY p.predictedStatus
    """)
    List<Object[]> findPredictionPercentages();
    List<Prediction> findByOrderByPredictedAtDesc();

    List<Prediction> findByMachineCompanyIdOrderByPredictedAtDesc(Long companyId);

    @Query("""
        SELECT p FROM Prediction p
        WHERE p.machine.id IN (
            SELECT m.id FROM User u
            JOIN u.authorizedMachines m
            WHERE u.id = :userId
              AND m.company.id = :companyId
        )
        ORDER BY p.predictedAt DESC
    """)
    List<Prediction> findByAuthorizedMachineOrderByPredictedAtDesc(
            @Param("userId") Long userId,
            @Param("companyId") Long companyId
    );

}

