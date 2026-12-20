package com.company.platform.audit.api;

import java.util.UUID;

public interface AuditFacade {
    void record(UUID actorId, String actorEmail, UUID organizationId, String category,
                String action, String entityType, String entityId, String description, String metadata);
}
