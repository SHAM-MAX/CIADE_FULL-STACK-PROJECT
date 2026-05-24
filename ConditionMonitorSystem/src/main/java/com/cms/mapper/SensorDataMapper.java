package com.cms.mapper;

import com.cms.dto.SensorDataResponse;
import com.cms.model.SensorData;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SensorDataMapper {
    @Mapping(source = "machine.id", target = "machineId")
    SensorDataResponse toDto(SensorData sensorData);
}
