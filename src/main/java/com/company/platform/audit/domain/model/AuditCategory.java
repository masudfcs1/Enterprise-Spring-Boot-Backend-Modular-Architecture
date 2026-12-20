package com.company.platform.audit.domain.model;

/**
 * Mirrors PostgreSQL native enum {@code audit_category}.
 */
public enum AuditCategory {
    AUTH,
    USER,
    ORGANIZATION,
    FILE,
    NOTIFICATION,
    SECURITY,
    SYSTEM
}
