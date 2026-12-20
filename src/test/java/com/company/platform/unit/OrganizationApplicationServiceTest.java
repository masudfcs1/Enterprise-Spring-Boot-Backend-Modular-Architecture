package com.company.platform.unit;

import com.company.platform.identity.api.IdentityFacade;
import com.company.platform.organization.application.service.OrganizationApplicationService;
import com.company.platform.organization.domain.entity.OrganizationEntity;
import com.company.platform.organization.domain.entity.OrganizationMemberEntity;
import com.company.platform.organization.domain.model.MembershipStatus;
import com.company.platform.organization.domain.model.OrganizationRole;
import com.company.platform.organization.infrastructure.repository.OrganizationJpaRepository;
import com.company.platform.organization.infrastructure.repository.OrganizationMemberJpaRepository;
import com.company.platform.organization.web.mapper.OrganizationWebMapper;
import com.company.platform.shared.exception.BusinessRuleException;
import com.company.platform.shared.exception.ForbiddenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganizationApplicationServiceTest {

    @Mock private OrganizationJpaRepository organizationRepository;
    @Mock private OrganizationMemberJpaRepository memberRepository;
    @Mock private IdentityFacade identityFacade;
    @Mock private OrganizationWebMapper mapper;
    @Mock private ApplicationEventPublisher eventPublisher;

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneOffset.UTC);
    private OrganizationApplicationService service;

    @BeforeEach
    void setUp() {
        service = new OrganizationApplicationService(
                organizationRepository, memberRepository, identityFacade, mapper, eventPublisher, clock);
    }

    @Test
    void nonMemberCannotViewOrganization() {
        UUID orgId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(memberRepository.existsByOrganizationIdAndUserIdAndStatus(orgId, userId, MembershipStatus.ACTIVE)).thenReturn(false);

        assertThatThrownBy(() -> service.getOrganization(orgId, userId, false))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void ownerCannotBeRemovedDirectly() {
        UUID orgId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        OrganizationEntity org = OrganizationEntity.create("Acme", "acme", null, null, ownerId, clock.instant());
        OrganizationMemberEntity ownerMember = OrganizationMemberEntity.create(org, ownerId, OrganizationRole.OWNER, ownerId, clock.instant());

        when(memberRepository.findByOrganizationIdAndUserIdAndStatus(orgId, ownerId, MembershipStatus.ACTIVE))
                .thenReturn(Optional.of(ownerMember));

        assertThatThrownBy(() -> service.removeMember(orgId, ownerId, ownerId, false))
                .isInstanceOf(BusinessRuleException.class);
    }
}
