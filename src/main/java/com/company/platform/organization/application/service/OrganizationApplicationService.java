package com.company.platform.organization.application.service;

import com.company.platform.identity.api.IdentityFacade;
import com.company.platform.organization.api.OrganizationFacade;
import com.company.platform.organization.api.dto.OrganizationDto;
import com.company.platform.organization.domain.entity.OrganizationEntity;
import com.company.platform.organization.domain.entity.OrganizationMemberEntity;
import com.company.platform.organization.domain.event.OrganizationCreatedEvent;
import com.company.platform.organization.domain.event.OrganizationMemberAddedEvent;
import com.company.platform.organization.domain.event.OrganizationMemberRemovedEvent;
import com.company.platform.organization.domain.event.OrganizationMemberRoleChangedEvent;
import com.company.platform.organization.domain.model.MembershipStatus;
import com.company.platform.organization.domain.model.OrganizationRole;
import com.company.platform.organization.domain.model.OrganizationStatus;
import com.company.platform.organization.infrastructure.repository.OrganizationJpaRepository;
import com.company.platform.organization.infrastructure.repository.OrganizationMemberJpaRepository;
import com.company.platform.organization.web.mapper.OrganizationWebMapper;
import com.company.platform.organization.web.request.AddMemberRequest;
import com.company.platform.organization.web.request.CreateOrganizationRequest;
import com.company.platform.organization.web.request.UpdateMemberRoleRequest;
import com.company.platform.organization.web.request.UpdateOrganizationRequest;
import com.company.platform.organization.web.response.OrganizationMemberResponse;
import com.company.platform.shared.config.CacheConfig;
import com.company.platform.shared.exception.BusinessRuleException;
import com.company.platform.shared.exception.ConflictException;
import com.company.platform.shared.exception.ForbiddenException;
import com.company.platform.shared.exception.ResourceNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrganizationApplicationService implements OrganizationFacade {

    private final OrganizationJpaRepository organizationRepository;
    private final OrganizationMemberJpaRepository memberRepository;
    private final IdentityFacade identityFacade;
    private final OrganizationWebMapper mapper;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public OrganizationApplicationService(
            OrganizationJpaRepository organizationRepository,
            OrganizationMemberJpaRepository memberRepository,
            IdentityFacade identityFacade,
            OrganizationWebMapper mapper,
            ApplicationEventPublisher eventPublisher,
            Clock clock) {
        this.organizationRepository = organizationRepository;
        this.memberRepository = memberRepository;
        this.identityFacade = identityFacade;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheConfig.CACHE_ORGANIZATIONS, key = "#organizationId")
    public Optional<OrganizationDto> findById(UUID organizationId) {
        return organizationRepository.findById(organizationId).map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isMember(UUID organizationId, UUID userId) {
        return memberRepository.existsByOrganizationIdAndUserIdAndStatus(organizationId, userId, MembershipStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasMinimumRole(UUID organizationId, UUID userId, String minimumRole) {
        OrganizationRole required = OrganizationRole.valueOf(minimumRole);
        return memberRepository.findByOrganizationIdAndUserIdAndStatus(organizationId, userId, MembershipStatus.ACTIVE)
                .map(member -> member.getRole().satisfies(required))
                .orElse(false);
    }

    @Transactional
    public OrganizationDto createOrganization(CreateOrganizationRequest request, UUID ownerId) {
        String slug = request.slug().trim().toLowerCase();
        if (organizationRepository.existsBySlugIgnoreCase(slug)) {
            throw new ConflictException("ORGANIZATION_SLUG_EXISTS", "An organization with this slug already exists");
        }
        Instant now = clock.instant();
        OrganizationEntity organization = OrganizationEntity.create(
                request.name(), slug, request.description(), request.logoUrl(), ownerId, now);
        organizationRepository.save(organization);

        OrganizationMemberEntity ownerMember = OrganizationMemberEntity.create(
                organization, ownerId, OrganizationRole.OWNER, ownerId, now);
        memberRepository.save(ownerMember);

        eventPublisher.publishEvent(new OrganizationCreatedEvent(
                organization.getId(), organization.getName(), organization.getSlug(), ownerId, now));
        return mapper.toDto(organization);
    }

    @Transactional(readOnly = true)
    public OrganizationDto getOrganization(UUID organizationId, UUID actorId, boolean isPlatformAdmin) {
        if (!isPlatformAdmin && !isMember(organizationId, actorId)) {
            throw new ForbiddenException("NOT_ORGANIZATION_MEMBER", "You do not belong to this organization");
        }
        OrganizationEntity org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));
        return mapper.toDto(org);
    }

    @Transactional(readOnly = true)
    public Page<OrganizationDto> listOrganizations(Pageable pageable) {
        return organizationRepository.findByStatus(OrganizationStatus.ACTIVE, pageable).map(mapper::toDto);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheConfig.CACHE_ORGANIZATIONS, key = "#organizationId")
    public OrganizationDto updateOrganization(UUID organizationId, UpdateOrganizationRequest request, UUID actorId, boolean isPlatformAdmin) {
        requireTenantRole(organizationId, actorId, OrganizationRole.ADMIN, isPlatformAdmin);
        OrganizationEntity org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));
        org.updateDetails(request.name(), request.description(), request.logoUrl());
        return mapper.toDto(organizationRepository.save(org));
    }

    @Transactional
    @CacheEvict(cacheNames = CacheConfig.CACHE_ORGANIZATIONS, key = "#organizationId")
    public void archiveOrganization(UUID organizationId, UUID actorId, boolean isPlatformAdmin) {
        requireTenantRole(organizationId, actorId, OrganizationRole.OWNER, isPlatformAdmin);
        OrganizationEntity org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));
        org.archive();
        organizationRepository.save(org);
    }

    @Transactional
    public OrganizationMemberResponse addMember(UUID organizationId, AddMemberRequest request, UUID actorId, boolean isPlatformAdmin) {
        requireTenantRole(organizationId, actorId, OrganizationRole.ADMIN, isPlatformAdmin);
        if (!identityFacade.existsById(request.userId())) {
            throw new ResourceNotFoundException("User", request.userId());
        }
        OrganizationEntity org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));
        OrganizationRole role = OrganizationRole.valueOf(request.role().trim().toUpperCase());
        Instant now = clock.instant();

        OrganizationMemberEntity member = memberRepository.findByOrganizationIdAndUserId(organizationId, request.userId())
                .map(existing -> {
                    if (existing.getStatus() == MembershipStatus.ACTIVE) {
                        throw new ConflictException("MEMBER_ALREADY_EXISTS", "User is already an active member of this organization");
                    }
                    existing.reactivate(role, actorId, now);
                    return existing;
                })
                .orElseGet(() -> OrganizationMemberEntity.create(org, request.userId(), role, actorId, now));

        memberRepository.save(member);
        eventPublisher.publishEvent(new OrganizationMemberAddedEvent(
                organizationId, org.getName(), request.userId(), role.name(), actorId, now));
        return mapper.toMemberResponse(member);
    }

    @Transactional(readOnly = true)
    public Page<OrganizationMemberResponse> listMembers(UUID organizationId, UUID actorId, boolean isPlatformAdmin, Pageable pageable) {
        requireTenantRole(organizationId, actorId, OrganizationRole.VIEWER, isPlatformAdmin);
        return memberRepository.findByOrganizationIdAndStatus(organizationId, MembershipStatus.ACTIVE, pageable)
                .map(mapper::toMemberResponse);
    }

    @Transactional
    public OrganizationMemberResponse updateMemberRole(UUID organizationId, UUID memberUserId, UpdateMemberRoleRequest request, UUID actorId, boolean isPlatformAdmin) {
        requireTenantRole(organizationId, actorId, OrganizationRole.OWNER, isPlatformAdmin);
        OrganizationMemberEntity member = memberRepository.findByOrganizationIdAndUserIdAndStatus(organizationId, memberUserId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("OrganizationMember", memberUserId));
        OrganizationRole previous = member.getRole();
        OrganizationRole next = OrganizationRole.valueOf(request.role().trim().toUpperCase());
        member.changeRole(next);
        memberRepository.save(member);
        eventPublisher.publishEvent(new OrganizationMemberRoleChangedEvent(
                organizationId, memberUserId, previous.name(), next.name(), actorId, clock.instant()));
        return mapper.toMemberResponse(member);
    }

    @Transactional
    public void removeMember(UUID organizationId, UUID memberUserId, UUID actorId, boolean isPlatformAdmin) {
        requireTenantRole(organizationId, actorId, OrganizationRole.ADMIN, isPlatformAdmin);
        OrganizationMemberEntity member = memberRepository.findByOrganizationIdAndUserIdAndStatus(organizationId, memberUserId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("OrganizationMember", memberUserId));
        if (member.getRole() == OrganizationRole.OWNER) {
            throw new BusinessRuleException("CANNOT_REMOVE_OWNER", "Organization owner cannot be removed directly");
        }
        member.remove();
        memberRepository.save(member);
        eventPublisher.publishEvent(new OrganizationMemberRemovedEvent(
                organizationId, memberUserId, actorId, clock.instant()));
    }

    private void requireTenantRole(UUID organizationId, UUID userId, OrganizationRole minimum, boolean isPlatformAdmin) {
        if (isPlatformAdmin) {
            return;
        }
        OrganizationMemberEntity member = memberRepository.findByOrganizationIdAndUserIdAndStatus(organizationId, userId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new ForbiddenException("NOT_ORGANIZATION_MEMBER", "You do not belong to this organization"));
        if (!member.getRole().satisfies(minimum)) {
            throw new ForbiddenException("INSUFFICIENT_ORG_ROLE", "Requires organization role " + minimum.name() + " or higher");
        }
    }
}
