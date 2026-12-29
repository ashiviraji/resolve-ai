package com.resolveai.backend.tenant.repository;

import com.resolveai.backend.config.PostgresTestContainerConfig;
import com.resolveai.backend.tenant.entity.Tenant;
import com.resolveai.backend.tenant.enums.TenantStatus;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(PostgresTestContainerConfig.class)
@Transactional
public class TenantRepositoryTest {


    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private EntityManager entityManager;




    @Test
    void shouldSaveTenantSuccessfully() {

        // Arrange
        Tenant tenant = new Tenant(
                "ABC Technologies",
                "abc-technologies"
        );

        // Act
        Tenant savedTenant =
                tenantRepository.saveAndFlush(tenant);

        entityManager.clear();

        Tenant persistedTenant = tenantRepository
                .findById(savedTenant.getId())
                .orElseThrow();

        // Assert
        assertThat(persistedTenant.getId())
                .isNotNull();

        assertThat(persistedTenant.getName())
                .isEqualTo("ABC Technologies");

        assertThat(persistedTenant.getSlug())
                .isEqualTo("abc-technologies");

        assertThat(persistedTenant.getStatus())
                .isEqualTo(TenantStatus.ACTIVE);

        assertThat(persistedTenant.getCreatedAt())
                .isNotNull();

        assertThat(persistedTenant.getUpdatedAt())
                .isEqualTo(persistedTenant.getCreatedAt());
    }


    @Test
    void shouldFindTenantById() {

        // Arrange
        Tenant tenant = new Tenant(
                "Banking Solutions",
                "banking-solutions"
        );

        Tenant savedTenant =
                tenantRepository.saveAndFlush(tenant);

        entityManager.clear();

        // Act
        var result = tenantRepository.findById(
                savedTenant.getId()
        );

        // Assert
        assertThat(result).isPresent();

        assertThat(result.orElseThrow().getName())
                .isEqualTo("Banking Solutions");
    }


    @Test
    void shouldFindTenantBySlug() {

        // Arrange
        Tenant tenant = new Tenant(
                "Global Solutions",
                "global-solutions"
        );

        tenantRepository.saveAndFlush(tenant);

        entityManager.clear();

        // Act
        var result = tenantRepository.findBySlug(
                "global-solutions"
        );

        // Assert
        assertThat(result).isPresent();

        assertThat(result.orElseThrow().getName())
                .isEqualTo("Global Solutions");
    }


    @Test
    void shouldReturnEmptyWhenSlugDoesNotExist() {

        // Act
        var result = tenantRepository.findBySlug(
                "nonexistent-tenant"
        );

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnTrueWhenSlugExists() {

        // Arrange
        Tenant tenant = new Tenant(
                "Healthcare Solutions",
                "healthcare-solutions"
        );

        tenantRepository.saveAndFlush(tenant);

        // Act
        boolean exists = tenantRepository.existsBySlug(
                "healthcare-solutions"
        );

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseWhenSlugDoesNotExist() {

        // Act
        boolean exists = tenantRepository.existsBySlug(
                "unknown-organisation"
        );

        // Assert
        assertThat(exists).isFalse();
    }

    @Test
    void shouldFindOnlyActiveTenants() {

        // Arrange
        Tenant activeTenant = new Tenant(
                "Active Company", "active-company"
        );

        Tenant suspendedTenant = new Tenant(
                "Suspended Company", "suspended-company"
        );

        suspendedTenant.changeStatus(TenantStatus.SUSPENDED);

        Tenant inactiveTenant = new Tenant(
                "Inactive Company", "inactive-company"
        );

        inactiveTenant.changeStatus(TenantStatus.INACTIVE);

        tenantRepository.save(activeTenant);
        tenantRepository.save(suspendedTenant);
        tenantRepository.save(inactiveTenant);

        tenantRepository.flush();
        entityManager.clear();

        // Act
        Page<Tenant> result = tenantRepository.findAllByStatus(
                TenantStatus.ACTIVE,
                PageRequest.of(0, 10)
        );

        // Assert
        assertThat(result.getContent())
                .extracting(Tenant::getSlug)
                .contains("active-company")
                .doesNotContain(
                        "suspended-company",
                        "inactive-company"
                );

        assertThat(result.getContent())
                .allMatch(tenant ->
                        tenant.getStatus() == TenantStatus.ACTIVE
                );
    }

    @Test
    void shouldReturnPaginatedTenants() {

        // Arrange
        for (int i = 1; i <= 5; i++) {

            Tenant tenant = new Tenant(
                    "Pagination Company " + i,
                    "pagination-company-" + i
            );

            tenant.changeStatus(TenantStatus.INACTIVE);
            tenantRepository.save(tenant);
        }

        tenantRepository.flush();
        entityManager.clear();

        // Act
        Page<Tenant> result = tenantRepository.findAllByStatus(
                TenantStatus.INACTIVE,
                PageRequest.of(
                        0,
                        2,
                        Sort.by("slug").ascending()
                )
        );

        // Assert
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(5);
        assertThat(result.getTotalPages()).isEqualTo(3);
        assertThat(result.getNumber()).isZero();
        assertThat(result.hasNext()).isTrue();

        assertThat(result.getContent())
                .extracting(Tenant::getSlug)
                .containsExactly(
                        "pagination-company-1",
                        "pagination-company-2"
                );
    }

    @Test
    void shouldRejectDuplicateSlug() {

        // Arrange
        Tenant firstTenant = new Tenant(
                "First Company", "duplicate-company"
        );

        tenantRepository.saveAndFlush(firstTenant);

        Tenant secondTenant = new Tenant(
                "Second Company", "duplicate-company"
        );

        // Act and Assert
        assertThatThrownBy(() ->
                tenantRepository.saveAndFlush(secondTenant)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldUpdateTenantDetails() {

        // Arrange
        Tenant tenant = new Tenant(
                "Original Company", "original-company"
        );

        var tenantId = tenantRepository
                .saveAndFlush(tenant)
                .getId();

        entityManager.clear();

        Tenant existingTenant = tenantRepository
                .findById(tenantId)
                .orElseThrow();

        // Act
        existingTenant.updateDetails(
                "Updated Company",
                "updated-company"
        );

        entityManager.flush();
        entityManager.clear();

        // Assert
        Tenant updatedTenant = tenantRepository
                .findById(tenantId)
                .orElseThrow();

        assertThat(updatedTenant.getName())
                .isEqualTo("Updated Company");

        assertThat(updatedTenant.getSlug())
                .isEqualTo("updated-company");
    }

    @Test
    void shouldMaintainAuditTimestamps() {

        // Arrange
        Tenant tenant = new Tenant(
                "Audit Company", "audit-company"
        );

        var tenantId = tenantRepository
                .saveAndFlush(tenant)
                .getId();

        entityManager.clear();

        Tenant existingTenant = tenantRepository
                .findById(tenantId)
                .orElseThrow();

        Instant originalCreatedAt = existingTenant.getCreatedAt();
        Instant originalUpdatedAt = existingTenant.getUpdatedAt();

        // Act
        existingTenant.updateDetails(
                "Updated Audit Company",
                "audit-company"
        );

        entityManager.flush();
        entityManager.clear();

        // Assert
        Tenant updatedTenant = tenantRepository
                .findById(tenantId)
                .orElseThrow();

        assertThat(updatedTenant.getCreatedAt())
                .isEqualTo(originalCreatedAt);

        assertThat(updatedTenant.getUpdatedAt())
                .isAfterOrEqualTo(originalUpdatedAt);
    }


    @Test
    void shouldUpdateTenantStatus() {

        // Arrange
        Tenant tenant = new Tenant(
                "Security Solutions",
                "security-solutions"
        );

        var tenantId = tenantRepository
                .saveAndFlush(tenant)
                .getId();

        entityManager.clear();

        Tenant existingTenant = tenantRepository
                .findById(tenantId)
                .orElseThrow();

        assertThat(existingTenant.getStatus())
                .isEqualTo(TenantStatus.ACTIVE);

        // Act
        existingTenant.changeStatus(
                TenantStatus.SUSPENDED
        );

        entityManager.flush();
        entityManager.clear();

        // Assert
        Tenant updatedTenant = tenantRepository
                .findById(tenantId)
                .orElseThrow();

        assertThat(updatedTenant.getStatus())
                .isEqualTo(TenantStatus.SUSPENDED);
    }





}
