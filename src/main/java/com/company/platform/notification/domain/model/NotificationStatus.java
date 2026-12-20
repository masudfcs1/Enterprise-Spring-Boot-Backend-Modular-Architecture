package com.company.platform.notification.domain.model;

/**
 * Mirrors PostgreSQL native enum {@code notification_status}.
 */
public enum NotificationStatus {
    PENDING,
    SENT,
    FAILED,
    READ
}
