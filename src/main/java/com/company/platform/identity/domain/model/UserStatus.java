package com.company.platform.identity.domain.model;

/**
 * Mirrors PostgreSQL native enum {@code user_status} defined in database/prisma/models/identity.prisma.
 */
public enum UserStatus {
    PENDING_VERIFICATION,
    ACTIVE,
    SUSPENDED,
    DEACTIVATED
}
