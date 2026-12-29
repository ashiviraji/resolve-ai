package com.resolveai.backend.tenant.service;

import com.resolveai.backend.tenant.dto.*;
import com.resolveai.backend.tenant.entity.Tenant;
import com.resolveai.backend.tenant.enums.TenantStatus;
import com.resolveai.backend.tenant.exception.*;
import com.resolveai.backend.tenant.mapper.TenantMapper;
import com.resolveai.backend.tenant.repository.TenantRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;
import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import org.springframework.dao.DataIntegrityViolationException;

import org.hibernate.exception.ConstraintViolationException;

import java.sql.SQLException;

@ExtendWith(MockitoExtension.class)
class TenantServiceTest {

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private TenantMapper tenantMapper;

    @InjectMocks
    private TenantService tenantService;


    private TenantResponse createResponse(
            UUID id,
            String name,
            String slug,
            TenantStatus status
    ) {

        Instant now = Instant.now();

        return new TenantResponse(
                id,
                name,
                slug,
                status,
                now,
                now
        );
    }

    @Test
    void shouldCreateTenantSuccessfully() {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "ABC Technologies",
                        "abc-technologies"
                );

        Tenant tenant = new Tenant(
                request.name(),
                request.slug()
        );

        TenantResponse expectedResponse = createResponse(
                UUID.randomUUID(),
                request.name(),
                request.slug(),
                TenantStatus.ACTIVE
        );

        when(tenantRepository.existsBySlug(request.slug()))
                .thenReturn(false);

        when(tenantMapper.toEntity(request))
                .thenReturn(tenant);

        when(tenantRepository.saveAndFlush(tenant))
                .thenReturn(tenant);

        when(tenantMapper.toResponse(tenant))
                .thenReturn(expectedResponse);

        // Act
        TenantResponse result =
                tenantService.createTenant(request);

        // Assert
        assertThat(result).isEqualTo(expectedResponse);

        assertThat(result.name())
                .isEqualTo("ABC Technologies");

        assertThat(result.status())
                .isEqualTo(TenantStatus.ACTIVE);

        verify(tenantRepository).existsBySlug(request.slug());

        verify(tenantMapper).toEntity(request);

        verify(tenantRepository).saveAndFlush(tenant);

        verify(tenantMapper).toResponse(tenant);
    }

    @Test
    void shouldRejectDuplicateTenantSlug() {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "ABC Technologies",
                        "abc-technologies"
                );

        when(tenantRepository.existsBySlug(request.slug()))
                .thenReturn(true);

        // Act and Assert
        assertThatThrownBy(() ->
                tenantService.createTenant(request)
        )
                .isInstanceOf(DuplicateTenantSlugException.class)
                .hasMessageContaining(request.slug());

        verify(tenantRepository)
                .existsBySlug(request.slug());

        verify(tenantRepository, never())
                .saveAndFlush(any(Tenant.class));

        verifyNoInteractions(tenantMapper);
    }

    @Test
    void shouldGetTenantByIdSuccessfully() {

        // Arrange
        UUID tenantId = UUID.randomUUID();

        Tenant tenant = new Tenant(
                "Banking Solutions",
                "banking-solutions"
        );

        TenantResponse expectedResponse = createResponse(
                tenantId,
                tenant.getName(),
                tenant.getSlug(),
                TenantStatus.ACTIVE
        );

        when(tenantRepository.findById(tenantId))
                .thenReturn(Optional.of(tenant));

        when(tenantMapper.toResponse(tenant))
                .thenReturn(expectedResponse);

        // Act
        TenantResponse result =
                tenantService.getTenantById(tenantId);

        // Assert
        assertThat(result).isEqualTo(expectedResponse);

        assertThat(result.id()).isEqualTo(tenantId);

        verify(tenantRepository).findById(tenantId);

        verify(tenantMapper).toResponse(tenant);
    }

    @Test
    void shouldThrowExceptionWhenTenantDoesNotExist() {

        // Arrange
        UUID tenantId = UUID.randomUUID();

        when(tenantRepository.findById(tenantId))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThatThrownBy(() ->
                tenantService.getTenantById(tenantId)
        )
                .isInstanceOf(TenantNotFoundException.class)
                .hasMessageContaining(tenantId.toString());

        verify(tenantRepository).findById(tenantId);

        verifyNoInteractions(tenantMapper);
    }


    @Test
    void shouldReturnAllTenantsWithPagination() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        Tenant tenant = new Tenant(
                "ABC Company",
                "abc-company"
        );

        TenantResponse response = createResponse(
                UUID.randomUUID(),
                tenant.getName(),
                tenant.getSlug(),
                TenantStatus.ACTIVE
        );

        Page<Tenant> tenantPage = new PageImpl<>(List.of(tenant), pageable, 1);

        when(tenantRepository.findAll(pageable))
                .thenReturn(tenantPage);

        when(tenantMapper.toResponse(tenant))
                .thenReturn(response);

        // Act
        Page<TenantResponse> result =
                tenantService.getAllTenants(null, pageable);

        // Assert
        assertThat(result.getContent())
                .containsExactly(response);

        assertThat(result.getTotalElements())
                .isEqualTo(1);

        assertThat(result.getTotalPages())
                .isEqualTo(1);

        assertThat(result.getNumber())
                .isZero();

        verify(tenantRepository).findAll(pageable);

        verify(tenantRepository, never())
                .findAllByStatus(any(), any(Pageable.class));
    }


    @Test
    void shouldReturnTenantsFilteredByStatus() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        Tenant tenant = new Tenant(
                "Suspended Company",
                "suspended-company"
        );

        tenant.changeStatus(TenantStatus.SUSPENDED);

        TenantResponse response = createResponse(
                UUID.randomUUID(),
                tenant.getName(),
                tenant.getSlug(),
                TenantStatus.SUSPENDED
        );

        Page<Tenant> tenantPage = new PageImpl<>(
                List.of(tenant),
                pageable,
                1
        );

        when(tenantRepository.findAllByStatus(
                TenantStatus.SUSPENDED,
                pageable
        )).thenReturn(tenantPage);

        when(tenantMapper.toResponse(tenant))
                .thenReturn(response);

        // Act
        Page<TenantResponse> result =
                tenantService.getAllTenants(
                        TenantStatus.SUSPENDED,
                        pageable
                );

        // Assert
        assertThat(result.getContent())
                .hasSize(1)
                .containsExactly(response);

        assertThat(result.getContent())
                .allMatch(item ->
                        item.status() == TenantStatus.SUSPENDED
                );

        verify(tenantRepository).findAllByStatus(
                TenantStatus.SUSPENDED,
                pageable
        );

        verify(tenantRepository, never())
                .findAll(any(Pageable.class));
    }


    @Test
    void shouldReturnEmptyPageWhenNoTenantsExist() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        when(tenantRepository.findAll(pageable))
                .thenReturn(Page.empty(pageable));

        // Act
        Page<TenantResponse> result =
                tenantService.getAllTenants(null, pageable);

        // Assert
        assertThat(result.getContent()).isEmpty();

        assertThat(result.getTotalElements()).isZero();

        assertThat(result.getTotalPages()).isZero();

        verify(tenantRepository).findAll(pageable);

        verifyNoInteractions(tenantMapper);
    }

    @Test
    void shouldUpdateTenantWithUnchangedSlug() {

        // Arrange
        UUID tenantId = UUID.randomUUID();

        Tenant tenant = new Tenant(
                "ABC Company",
                "abc-company"
        );

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "ABC Technologies",
                        "abc-company"
                );

        TenantResponse expectedResponse = createResponse(
                tenantId,
                request.name(),
                request.slug(),
                TenantStatus.ACTIVE
        );

        when(tenantRepository.findById(tenantId))
                .thenReturn(Optional.of(tenant));

        doAnswer(invocation -> {

            Tenant existingTenant = invocation.getArgument(0);

            UpdateTenantRequest updateRequest =
                    invocation.getArgument(1);

            existingTenant.updateDetails(
                    updateRequest.name(),
                    updateRequest.slug()
            );

            return null;

        }).when(tenantMapper).updateEntity(tenant, request);

        when(tenantRepository.saveAndFlush(tenant))
                .thenReturn(tenant);

        when(tenantMapper.toResponse(tenant))
                .thenReturn(expectedResponse);

        // Act
        TenantResponse result =
                tenantService.updateTenant(tenantId, request);

        // Assert
        assertThat(result).isEqualTo(expectedResponse);

        assertThat(tenant.getName())
                .isEqualTo("ABC Technologies");

        assertThat(tenant.getSlug())
                .isEqualTo("abc-company");

        verify(tenantRepository, never())
                .existsBySlug(anyString());

        verify(tenantMapper).updateEntity(tenant, request);

        verify(tenantRepository).saveAndFlush(tenant);
    }

    @Test
    void shouldUpdateTenantWithNewSlug() {

        // Arrange
        UUID tenantId = UUID.randomUUID();

        Tenant tenant = new Tenant(
                "ABC Company",
                "abc-company"
        );

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "XYZ Technologies",
                        "xyz-technologies"
                );

        TenantResponse expectedResponse = createResponse(
                tenantId,
                request.name(),
                request.slug(),
                TenantStatus.ACTIVE
        );

        when(tenantRepository.findById(tenantId))
                .thenReturn(Optional.of(tenant));

        when(tenantRepository.existsBySlug(request.slug()))
                .thenReturn(false);

        doAnswer(invocation -> {

            Tenant existingTenant = invocation.getArgument(0);

            UpdateTenantRequest updateRequest =
                    invocation.getArgument(1);

            existingTenant.updateDetails(
                    updateRequest.name(),
                    updateRequest.slug()
            );

            return null;

        }).when(tenantMapper).updateEntity(tenant, request);

        when(tenantRepository.saveAndFlush(tenant))
                .thenReturn(tenant);

        when(tenantMapper.toResponse(tenant))
                .thenReturn(expectedResponse);

        // Act
        TenantResponse result =
                tenantService.updateTenant(tenantId, request);

        // Assert
        assertThat(result).isEqualTo(expectedResponse);

        ArgumentCaptor<Tenant> captor =
                ArgumentCaptor.forClass(Tenant.class);

        verify(tenantRepository)
                .saveAndFlush(captor.capture());

        Tenant capturedTenant = captor.getValue();

        assertThat(capturedTenant.getName())
                .isEqualTo("XYZ Technologies");

        assertThat(capturedTenant.getSlug())
                .isEqualTo("xyz-technologies");

        InOrder inOrder = inOrder(
                tenantRepository,
                tenantMapper
        );

        inOrder.verify(tenantRepository)
                .findById(tenantId);

        inOrder.verify(tenantRepository)
                .existsBySlug(request.slug());

        inOrder.verify(tenantMapper)
                .updateEntity(tenant, request);

        inOrder.verify(tenantRepository)
                .saveAndFlush(tenant);

        inOrder.verify(tenantMapper)
                .toResponse(tenant);
    }

    @Test
    void shouldRejectUpdateWithDuplicateSlug() {

        // Arrange
        UUID tenantId = UUID.randomUUID();

        Tenant tenant = new Tenant(
                "ABC Company",
                "abc-company"
        );

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "Updated Company",
                        "xyz-company"
                );

        when(tenantRepository.findById(tenantId))
                .thenReturn(Optional.of(tenant));

        when(tenantRepository.existsBySlug(request.slug()))
                .thenReturn(true);

        // Act and Assert
        assertThatThrownBy(() ->
                tenantService.updateTenant(tenantId, request)
        )
                .isInstanceOf(DuplicateTenantSlugException.class)
                .hasMessageContaining("xyz-company");

        verify(tenantRepository).findById(tenantId);

        verify(tenantRepository)
                .existsBySlug(request.slug());

        verify(tenantRepository, never())
                .saveAndFlush(any(Tenant.class));

        verifyNoInteractions(tenantMapper);

        assertThat(tenant.getName())
                .isEqualTo("ABC Company");

        assertThat(tenant.getSlug())
                .isEqualTo("abc-company");
    }

    @Test
    void shouldRejectUpdateWhenTenantDoesNotExist() {

        // Arrange
        UUID tenantId = UUID.randomUUID();

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "Updated Company",
                        "updated-company"
                );

        when(tenantRepository.findById(tenantId))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThatThrownBy(() ->
                tenantService.updateTenant(tenantId, request)
        )
                .isInstanceOf(TenantNotFoundException.class)
                .hasMessageContaining(tenantId.toString());

        verify(tenantRepository).findById(tenantId);

        verify(tenantRepository, never())
                .existsBySlug(anyString());

        verify(tenantRepository, never())
                .saveAndFlush(any(Tenant.class));

        verifyNoInteractions(tenantMapper);
    }

    @Test
    void shouldUpdateTenantStatusSuccessfully() {

        // Arrange
        UUID tenantId = UUID.randomUUID();

        Tenant tenant = new Tenant(
                "ABC Company",
                "abc-company"
        );

        UpdateTenantStatusRequest request =
                new UpdateTenantStatusRequest(
                        TenantStatus.SUSPENDED
                );

        TenantResponse expectedResponse = createResponse(
                tenantId,
                tenant.getName(),
                tenant.getSlug(),
                TenantStatus.SUSPENDED
        );

        when(tenantRepository.findById(tenantId))
                .thenReturn(Optional.of(tenant));

        when(tenantRepository.saveAndFlush(tenant))
                .thenReturn(tenant);

        when(tenantMapper.toResponse(tenant))
                .thenReturn(expectedResponse);

        // Act
        TenantResponse result =
                tenantService.updateTenantStatus(
                        tenantId,
                        request
                );

        // Assert
        assertThat(result).isEqualTo(expectedResponse);

        ArgumentCaptor<Tenant> captor =
                ArgumentCaptor.forClass(Tenant.class);

        verify(tenantRepository)
                .saveAndFlush(captor.capture());

        Tenant capturedTenant = captor.getValue();

        assertThat(capturedTenant.getStatus())
                .isEqualTo(TenantStatus.SUSPENDED);

        assertThat(capturedTenant.getName())
                .isEqualTo("ABC Company");

        assertThat(capturedTenant.getSlug())
                .isEqualTo("abc-company");

        verify(tenantRepository, never())
                .existsBySlug(anyString());
    }

    @Test
    void shouldRejectStatusUpdateWhenTenantDoesNotExist() {

        // Arrange
        UUID tenantId = UUID.randomUUID();

        UpdateTenantStatusRequest request =
                new UpdateTenantStatusRequest(
                        TenantStatus.SUSPENDED
                );

        when(tenantRepository.findById(tenantId))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThatThrownBy(() ->
                tenantService.updateTenantStatus(
                        tenantId,
                        request
                )
        )
                .isInstanceOf(TenantNotFoundException.class)
                .hasMessageContaining(tenantId.toString());

        verify(tenantRepository).findById(tenantId);

        verify(tenantRepository, never())
                .saveAndFlush(any(Tenant.class));

        verifyNoInteractions(tenantMapper);
    }

    @Test
    void shouldHandleDatabaseDuplicateSlugViolation() {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "ABC Company",
                        "abc-company"
                );

        Tenant tenant = new Tenant(
                request.name(),
                request.slug()
        );

        SQLException sqlException = new SQLException(
                "Duplicate key value violates unique constraint",
                "23505"
        );

        ConstraintViolationException constraintException =
                new ConstraintViolationException(
                        "Duplicate tenant slug",
                        sqlException,
                        "uk_tenants_slug"
                );

        DataIntegrityViolationException databaseException =
                new DataIntegrityViolationException(
                        "Could not execute statement",
                        constraintException
                );

        when(tenantRepository.existsBySlug(request.slug()))
                .thenReturn(false);

        when(tenantMapper.toEntity(request))
                .thenReturn(tenant);

        when(tenantRepository.saveAndFlush(tenant))
                .thenThrow(databaseException);

        // Act and Assert
        assertThatThrownBy(() ->
                tenantService.createTenant(request)
        )
                .isInstanceOf(DuplicateTenantSlugException.class)
                .hasMessageContaining(request.slug())
                .hasCause(databaseException);

        verify(tenantRepository)
                .existsBySlug(request.slug());

        verify(tenantRepository).saveAndFlush(tenant);

        verify(tenantMapper, never())
                .toResponse(any(Tenant.class));
    }

    @Test
    void shouldPropagateUnrelatedDatabaseException() {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "ABC Company",
                        "abc-company"
                );

        Tenant tenant = new Tenant(
                request.name(),
                request.slug()
        );

        SQLException sqlException = new SQLException(
                "Check constraint violation",
                "23514"
        );

        ConstraintViolationException constraintException =
                new ConstraintViolationException(
                        "Invalid tenant status",
                        sqlException,
                        "chk_tenants_status"
                );

        DataIntegrityViolationException databaseException =
                new DataIntegrityViolationException(
                        "Could not execute statement",
                        constraintException
                );

        when(tenantRepository.existsBySlug(request.slug()))
                .thenReturn(false);

        when(tenantMapper.toEntity(request))
                .thenReturn(tenant);

        when(tenantRepository.saveAndFlush(tenant))
                .thenThrow(databaseException);

        // Act and Assert
        assertThatThrownBy(() ->
                tenantService.createTenant(request)
        )
                .isSameAs(databaseException);

        verify(tenantRepository).saveAndFlush(tenant);

        verify(tenantMapper, never())
                .toResponse(any(Tenant.class));
    }
}