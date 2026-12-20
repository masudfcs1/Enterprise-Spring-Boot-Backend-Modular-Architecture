package com.company.platform.audit.web.mapper;

import com.company.platform.audit.api.dto.AuditLogDto;
import com.company.platform.audit.domain.entity.AuditLogEntity;
import org.mapstruct.Mapper;

@Mapper
public interface AuditWebMapper {
    AuditLogDto toDto(AuditLogEntity entity);
}
