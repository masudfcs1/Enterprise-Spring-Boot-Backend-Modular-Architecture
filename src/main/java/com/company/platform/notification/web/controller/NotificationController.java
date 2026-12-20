package com.company.platform.notification.web.controller;

import com.company.platform.notification.api.dto.NotificationDto;
import com.company.platform.notification.application.service.NotificationApplicationService;
import com.company.platform.notification.web.request.UpdateNotificationPreferenceRequest;
import com.company.platform.notification.web.response.NotificationPreferenceResponse;
import com.company.platform.shared.pagination.PageRequestParams;
import com.company.platform.shared.pagination.PageResponse;
import com.company.platform.shared.response.ApiResponse;
import com.company.platform.shared.security.CurrentUserProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notifications", description = "In-app notifications, history, and notification preferences")
public class NotificationController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "status", "type");

    private final NotificationApplicationService notificationService;
    private final CurrentUserProvider currentUserProvider;

    public NotificationController(NotificationApplicationService notificationService, CurrentUserProvider currentUserProvider) {
        this.notificationService = notificationService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    @Operation(summary = "List notifications for the current user")
    public ApiResponse<PageResponse<NotificationDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        UUID userId = currentUserProvider.requireUserId();
        Pageable pageable = PageRequestParams.toPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS, "createdAt");
        return ApiResponse.ok(PageResponse.from(notificationService.listForUser(userId, pageable)));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get count of unread in-app notifications")
    public ApiResponse<Map<String, Long>> unreadCount() {
        long count = notificationService.countUnread(currentUserProvider.requireUserId());
        return ApiResponse.ok(Map.of("unreadCount", count));
    }

    @PatchMapping("/{notificationId}/read")
    @Operation(summary = "Mark a notification as read")
    public ApiResponse<NotificationDto> markRead(@PathVariable UUID notificationId) {
        return ApiResponse.ok(notificationService.markAsRead(notificationId, currentUserProvider.requireUserId()));
    }

    @GetMapping("/preferences")
    @Operation(summary = "Get current user's notification preferences")
    public ApiResponse<List<NotificationPreferenceResponse>> getPreferences() {
        return ApiResponse.ok(notificationService.getPreferences(currentUserProvider.requireUserId()));
    }

    @PutMapping("/preferences")
    @Operation(summary = "Create or update a notification preference")
    public ApiResponse<NotificationPreferenceResponse> updatePreference(
            @Valid @RequestBody UpdateNotificationPreferenceRequest request) {
        return ApiResponse.ok(notificationService.updatePreference(currentUserProvider.requireUserId(), request));
    }
}
