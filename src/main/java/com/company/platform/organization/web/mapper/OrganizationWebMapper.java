package com.company.platform.organization.web.mapper;

import com.company.platform.organization.api.dto.OrganizationDto;
import com.company.platform.organization.domain.entity.OrganizationEntity;
import com.company.platform.organization.domain.entity.OrganizationMemberEntity;
import com.company.platform.organization.web.response.OrganizationMemberResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface OrganizationWebMapper {

    OrganizationDto toDto(OrganizationEntity entity);

    @Mapping(target = "organizationId", source = "organization.id")
    OrganizationMemberResponse toMemberResponse(OrganizationMemberEntity entity);
}
