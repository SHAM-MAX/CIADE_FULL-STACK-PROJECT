package com.cms.mapper;

import com.cms.dto.AlertResponse;
import com.cms.model.Alert;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AlertMapper {
    @Mapping(source = "machine.id", target = "machineId")
    AlertResponse toDto(Alert alert);
}
