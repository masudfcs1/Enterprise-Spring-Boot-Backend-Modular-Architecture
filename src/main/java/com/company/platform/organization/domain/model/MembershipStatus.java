package com.company.platform.organization.domain.model;

/**
 * Mirrors PostgreSQL native enum {@code membership_status}.
 */
public enum MembershipStatus {
    INVITED,
    ACTIVE,
    SUSPENDED,
    REMOVED
}
