package com.company.platform.notification.web.mapper;

import com.company.platform.notification.api.dto.NotificationDto;
import com.company.platform.notification.domain.entity.NotificationEntity;
import com.company.platform.notification.domain.entity.NotificationPreferenceEntity;
import com.company.platform.notification.web.response.NotificationPreferenceResponse;
import org.mapstruct.Mapper;

@Mapper
public interface NotificationWebMapper {

    NotificationDto toDto(NotificationEntity entity);

    NotificationPreferenceResponse toPreferenceResponse(NotificationPreferenceEntity entity);
}
