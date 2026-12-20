package com.company.platform.audit.web.controller;

import com.company.platform.audit.api.dto.AuditLogDto;
import com.company.platform.audit.application.service.AuditApplicationService;
import com.company.platform.shared.pagination.PageRequestParams;
import com.company.platform.shared.pagination.PageResponse;
import com.company.platform.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/audit")
@Tag(name = "Audit Logs", description = "Immutable security, activity, and entity audit history")
public class AuditController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("occurredAt", "category", "action");

    private final AuditApplicationService auditService;

    public AuditController(AuditApplicationService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('audit:read') or hasRole('ADMIN') or hasRole('AUDITOR')")
    @Operation(summary = "Query audit logs with optional filtering and pagination")
    public ApiResponse<PageResponse<AuditLogDto>> query(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) UUID organizationId,
            @RequestParam(required = false) UUID actorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "occurredAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Pageable pageable = PageRequestParams.toPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS, "occurredAt");
        return ApiResponse.ok(PageResponse.from(auditService.query(category, organizationId, actorId, pageable)));
    }
}
