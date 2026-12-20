package com.company.platform.identity.web.mapper;

import com.company.platform.identity.application.service.AuthApplicationService;
import com.company.platform.identity.web.response.AuthResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface AuthWebMapper {

    @Mapping(target = "tokenType", constant = "Bearer")
    AuthResponse toResponse(AuthApplicationService.TokenPair tokenPair);
}
