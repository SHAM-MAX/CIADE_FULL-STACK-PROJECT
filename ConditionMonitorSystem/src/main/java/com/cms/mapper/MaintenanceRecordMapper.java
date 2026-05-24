package com.cms.mapper;

import com.cms.dto.MaintenanceRecordResponse;
import com.cms.model.MaintenanceRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MaintenanceRecordMapper {
    @Mapping(source = "machine.id", target = "machineId")
    MaintenanceRecordResponse toDto(MaintenanceRecord record);
}
