package com.resolveai.backend.tenant.mapper;

import com.resolveai.backend.tenant.dto.CreateTenantRequest;
import com.resolveai.backend.tenant.dto.UpdateTenantRequest;
import com.resolveai.backend.tenant.dto.TenantResponse;
import com.resolveai.backend.tenant.entity.Tenant;
import com.resolveai.backend.tenant.enums.TenantStatus;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;

import org.springframework.test.util.ReflectionTestUtils;
import static org.assertj.core.api.Assertions.assertThat;

class TenantMapperTest {

    private final TenantMapper tenantMapper =
            new TenantMapper();


    @Test
    void shouldMapCreateRequestToEntity() {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "ABC Technologies",
                        "abc-technologies"
                );

        // Act
        Tenant tenant = tenantMapper.toEntity(request);

        // Assert
        assertThat(tenant.getName())
                .isEqualTo(request.name());

        assertThat(tenant.getSlug())
                .isEqualTo(request.slug());
    }


    @Test
    void shouldPreserveDefaultEntityValues() {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "ABC Technologies",
                        "abc-technologies"
                );

        // Act
        Tenant tenant = tenantMapper.toEntity(request);

        // Assert
        assertThat(tenant.getStatus())
                .isEqualTo(TenantStatus.ACTIVE);

        assertThat(tenant.getId()).isNull();

        assertThat(tenant.getCreatedAt()).isNull();

        assertThat(tenant.getUpdatedAt()).isNull();
    }

    @Test
    void shouldMapEntityToResponse() {

        // Arrange
        Tenant tenant = new Tenant(
                "ABC Technologies",
                "abc-technologies"
        );

        UUID tenantId = UUID.randomUUID();

        Instant createdAt =
                Instant.parse("2026-12-01T10:00:00Z");

        Instant updatedAt =
                Instant.parse("2026-12-02T10:00:00Z");

        ReflectionTestUtils.setField(
                tenant, "id", tenantId
        );

        ReflectionTestUtils.setField(
                tenant, "createdAt", createdAt
        );

        ReflectionTestUtils.setField(
                tenant, "updatedAt", updatedAt
        );

        tenant.changeStatus(TenantStatus.SUSPENDED);

        // Act
        TenantResponse response =
                tenantMapper.toResponse(tenant);

        // Assert
        assertThat(response.id()).isEqualTo(tenantId);

        assertThat(response.name())
                .isEqualTo("ABC Technologies");

        assertThat(response.slug())
                .isEqualTo("abc-technologies");

        assertThat(response.status())
                .isEqualTo(TenantStatus.SUSPENDED);

        assertThat(response.createdAt())
                .isEqualTo(createdAt);

        assertThat(response.updatedAt())
                .isEqualTo(updatedAt);
    }

    @Test
    void shouldUpdateExistingTenant() {

        // Arrange
        Tenant tenant = new Tenant(
                "Original Company",
                "original-company"
        );

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "Updated Company",
                        "updated-company"
                );

        // Act
        tenantMapper.updateEntity(tenant, request);

        // Assert
        assertThat(tenant.getName())
                .isEqualTo("Updated Company");

        assertThat(tenant.getSlug())
                .isEqualTo("updated-company");
    }

    @Test
    void shouldPreserveExistingTenantInformation() {

        // Arrange
        Tenant tenant = new Tenant(
                "Original Company",
                "original-company"
        );

        UUID tenantId = UUID.randomUUID();

        Instant createdAt =
                Instant.parse("2026-12-01T10:00:00Z");

        Instant updatedAt =
                Instant.parse("2026-12-02T10:00:00Z");

        ReflectionTestUtils.setField(
                tenant, "id", tenantId
        );

        ReflectionTestUtils.setField(
                tenant, "createdAt", createdAt
        );

        ReflectionTestUtils.setField(
                tenant, "updatedAt", updatedAt
        );

        tenant.changeStatus(TenantStatus.SUSPENDED);

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "Updated Company",
                        "updated-company"
                );

        // Act
        tenantMapper.updateEntity(tenant, request);

        // Assert
        assertThat(tenant.getId()).isEqualTo(tenantId);

        assertThat(tenant.getStatus())
                .isEqualTo(TenantStatus.SUSPENDED);

        assertThat(tenant.getCreatedAt())
                .isEqualTo(createdAt);

        assertThat(tenant.getUpdatedAt())
                .isEqualTo(updatedAt);
    }

}