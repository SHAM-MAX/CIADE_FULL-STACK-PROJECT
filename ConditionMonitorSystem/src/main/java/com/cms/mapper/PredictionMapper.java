package com.cms.mapper;

import com.cms.dto.PredictionResponse;
import com.cms.model.Prediction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PredictionMapper {
    @Mapping(source = "machine.id", target = "machineId")
    PredictionResponse toDto(Prediction prediction);
}
