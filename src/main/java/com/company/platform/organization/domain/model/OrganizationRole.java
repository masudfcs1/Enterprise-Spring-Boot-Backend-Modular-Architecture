package com.company.platform.organization.domain.model;

/**
 * Mirrors PostgreSQL native enum {@code organization_role}.
 */
public enum OrganizationRole {
    OWNER(4),
    ADMIN(3),
    MEMBER(2),
    VIEWER(1);

    private final int rank;

    OrganizationRole(int rank) {
        this.rank = rank;
    }

    public boolean satisfies(OrganizationRole minimum) {
        return this.rank >= minimum.rank;
    }
}
