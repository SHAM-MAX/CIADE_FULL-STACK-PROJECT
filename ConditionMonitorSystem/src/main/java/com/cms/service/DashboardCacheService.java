package com.cms.service;

import com.cms.model.Prediction;
import com.cms.repository.PredictionRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardCacheService {

    private final PredictionRepository predictionRepository;

    public DashboardCacheService(PredictionRepository predictionRepository) {
        this.predictionRepository = predictionRepository;
    }

    // =========================
    // CACHE: LATEST MACHINE HEALTH
    // =========================
    @Cacheable(value = "latestMachineHealth")
    public List<Prediction> getLatestPredictionsPerMachine() {
        return predictionRepository.findLatestPredictionsPerMachine();
    }

    // =========================
    // CACHE INVALIDATION (WRITE EVENT)
    // =========================
    @CacheEvict(value = "latestMachineHealth", allEntries = true)
    public void evictLatestMachineHealthCache() {
        // No logic needed
        // Annotation does the work
    }
}

