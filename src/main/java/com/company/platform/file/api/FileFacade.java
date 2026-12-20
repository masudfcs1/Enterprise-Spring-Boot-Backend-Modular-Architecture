package com.company.platform.file.api;

import com.company.platform.file.api.dto.FileMetadataDto;

import java.util.Optional;
import java.util.UUID;

public interface FileFacade {
    Optional<FileMetadataDto> findMetadataById(UUID fileId);
}
