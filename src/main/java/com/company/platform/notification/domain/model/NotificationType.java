package com.company.platform.notification.domain.model;

/**
 * Mirrors PostgreSQL native enum {@code notification_type}.
 */
public enum NotificationType {
    WELCOME,
    EMAIL_VERIFICATION,
    PASSWORD_RESET,
    ORGANIZATION_INVITE,
    SECURITY_ALERT,
    SYSTEM
}
