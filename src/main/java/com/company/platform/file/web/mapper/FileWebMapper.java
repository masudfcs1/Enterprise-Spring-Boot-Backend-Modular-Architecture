package com.company.platform.file.web.mapper;

import com.company.platform.file.api.dto.FileMetadataDto;
import com.company.platform.file.domain.entity.FileMetadataEntity;
import org.mapstruct.Mapper;

@Mapper
public interface FileWebMapper {
    FileMetadataDto toDto(FileMetadataEntity entity);
}
