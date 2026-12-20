package com.company.platform.organization.web.controller;

import com.company.platform.organization.api.dto.OrganizationDto;
import com.company.platform.organization.application.service.OrganizationApplicationService;
import com.company.platform.organization.web.request.AddMemberRequest;
import com.company.platform.organization.web.request.CreateOrganizationRequest;
import com.company.platform.organization.web.request.UpdateMemberRoleRequest;
import com.company.platform.organization.web.request.UpdateOrganizationRequest;
import com.company.platform.organization.web.response.OrganizationMemberResponse;
import com.company.platform.shared.pagination.PageRequestParams;
import com.company.platform.shared.pagination.PageResponse;
import com.company.platform.shared.response.ApiResponse;
import com.company.platform.shared.security.AuthenticatedUser;
import com.company.platform.shared.security.CurrentUserProvider;
import com.company.platform.shared.security.RoleConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations")
@Tag(name = "Organizations", description = "Multi-tenant organization and membership management")
public class OrganizationController {

    private static final Set<String> ORG_SORT_FIELDS = Set.of("createdAt", "name", "slug");
    private static final Set<String> MEMBER_SORT_FIELDS = Set.of("joinedAt", "role");

    private final OrganizationApplicationService organizationService;
    private final CurrentUserProvider currentUserProvider;

    public OrganizationController(OrganizationApplicationService organizationService, CurrentUserProvider currentUserProvider) {
        this.organizationService = organizationService;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('org:write') or hasRole('ADMIN')")
    @Operation(summary = "Create a new organization (caller becomes OWNER)")
    public ResponseEntity<ApiResponse<OrganizationDto>> create(@Valid @RequestBody CreateOrganizationRequest request) {
        UUID userId = currentUserProvider.requireUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(organizationService.createOrganization(request, userId)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List active organizations (Platform Admin)")
    public ApiResponse<PageResponse<OrganizationDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Pageable pageable = PageRequestParams.toPageable(page, size, sortBy, direction, ORG_SORT_FIELDS, "createdAt");
        return ApiResponse.ok(PageResponse.from(organizationService.listOrganizations(pageable)));
    }

    @GetMapping("/{organizationId}")
    @Operation(summary = "Get organization details (member or Admin)")
    public ApiResponse<OrganizationDto> get(@PathVariable UUID organizationId) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        return ApiResponse.ok(organizationService.getOrganization(organizationId, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN)));
    }

    @PutMapping("/{organizationId}")
    @Operation(summary = "Update organization details (org ADMIN/OWNER)")
    public ApiResponse<OrganizationDto> update(@PathVariable UUID organizationId, @Valid @RequestBody UpdateOrganizationRequest request) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        return ApiResponse.ok(organizationService.updateOrganization(organizationId, request, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN)));
    }

    @DeleteMapping("/{organizationId}")
    @Operation(summary = "Archive organization (org OWNER)")
    public ApiResponse<Void> archive(@PathVariable UUID organizationId) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        organizationService.archiveOrganization(organizationId, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN));
        return ApiResponse.ok();
    }

    @GetMapping("/{organizationId}/members")
    @Operation(summary = "List members of an organization")
    public ApiResponse<PageResponse<OrganizationMemberResponse>> listMembers(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "joinedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        Pageable pageable = PageRequestParams.toPageable(page, size, sortBy, direction, MEMBER_SORT_FIELDS, "joinedAt");
        return ApiResponse.ok(PageResponse.from(organizationService.listMembers(
                organizationId, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN), pageable)));
    }

    @PostMapping("/{organizationId}/members")
    @Operation(summary = "Add a member to an organization (org ADMIN/OWNER)")
    public ResponseEntity<ApiResponse<OrganizationMemberResponse>> addMember(
            @PathVariable UUID organizationId,
            @Valid @RequestBody AddMemberRequest request) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                organizationService.addMember(organizationId, request, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN))));
    }

    @PatchMapping("/{organizationId}/members/{userId}/role")
    @Operation(summary = "Change a member's organization role (org OWNER)")
    public ApiResponse<OrganizationMemberResponse> updateRole(
            @PathVariable UUID organizationId,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateMemberRoleRequest request) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        return ApiResponse.ok(organizationService.updateMemberRole(
                organizationId, userId, request, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN)));
    }

    @DeleteMapping("/{organizationId}/members/{userId}")
    @Operation(summary = "Remove a member from an organization (org ADMIN/OWNER)")
    public ApiResponse<Void> removeMember(@PathVariable UUID organizationId, @PathVariable UUID userId) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        organizationService.removeMember(organizationId, userId, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN));
        return ApiResponse.ok();
    }
}
