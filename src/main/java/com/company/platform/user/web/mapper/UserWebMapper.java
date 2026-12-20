package com.company.platform.user.web.mapper;

import com.company.platform.user.api.dto.UserProfileDto;
import com.company.platform.user.domain.entity.UserProfileEntity;
import com.company.platform.user.domain.entity.UserSettingsEntity;
import com.company.platform.user.web.response.UserSettingsResponse;
import org.mapstruct.Mapper;

@Mapper
public interface UserWebMapper {

    UserProfileDto toDto(UserProfileEntity entity);

    UserSettingsResponse toSettingsResponse(UserSettingsEntity entity);
}
