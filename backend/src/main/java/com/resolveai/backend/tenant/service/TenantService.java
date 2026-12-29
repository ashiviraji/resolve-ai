package com.resolveai.backend.tenant.service;

import com.resolveai.backend.tenant.dto.CreateTenantRequest;
import com.resolveai.backend.tenant.dto.UpdateTenantRequest;
import com.resolveai.backend.tenant.dto.UpdateTenantStatusRequest;
import com.resolveai.backend.tenant.dto.TenantResponse;

import com.resolveai.backend.tenant.entity.Tenant;
import com.resolveai.backend.tenant.enums.TenantStatus;
import com.resolveai.backend.tenant.exception.TenantNotFoundException;
import com.resolveai.backend.tenant.mapper.TenantMapper;
import com.resolveai.backend.tenant.repository.TenantRepository;

import com.resolveai.backend.tenant.exception.DuplicateTenantSlugException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.dao.DataIntegrityViolationException;


import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class TenantService {

    private final TenantRepository tenantRepository;
    private final TenantMapper tenantMapper;

    public TenantService(
            TenantRepository tenantRepository,
            TenantMapper tenantMapper
    ) {
        this.tenantRepository = tenantRepository;
        this.tenantMapper = tenantMapper;
    }


    @Transactional
    public TenantResponse createTenant(
            CreateTenantRequest request
    ) {

        // Step 1: Validate slug uniqueness
        if (tenantRepository.existsBySlug(request.slug())) {
            throw new DuplicateTenantSlugException(
                    request.slug()
            );
        }

        // Step 2: Convert DTO into entity
        Tenant tenant = tenantMapper.toEntity(request);

        // Step 3: Persist entity
        Tenant savedTenant = saveTenant(tenant);

        // Step 4: Convert entity into response
        return tenantMapper.toResponse(savedTenant);
    }

    private Tenant saveTenant(Tenant tenant) {

        try {

            return tenantRepository.saveAndFlush(tenant);

        } catch (DataIntegrityViolationException exception) {

            Throwable cause = exception;

            while (cause != null) {

                if (cause instanceof
                        org.hibernate.exception.ConstraintViolationException
                                violation) {

                    if ("uk_tenants_slug".equals(
                            violation.getConstraintName()
                    )) {
                        throw new DuplicateTenantSlugException(
                                tenant.getSlug(),
                                exception
                        );
                    }
                }

                cause = cause.getCause();
            }

            throw exception;
        }
    }


    public TenantResponse getTenantById(UUID tenantId) {

        Tenant tenant = findTenantOrThrow(tenantId);

        return tenantMapper.toResponse(tenant);
    }

    private Tenant findTenantOrThrow(UUID tenantId) {

        return tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new TenantNotFoundException(tenantId)
                );
    }

    public Page<TenantResponse> getAllTenants(
            TenantStatus status,
            Pageable pageable
    ) {

        Page<Tenant> tenants;

        if (status == null) {

            tenants = tenantRepository.findAll(pageable);

        } else {

            tenants = tenantRepository.findAllByStatus(
                    status,
                    pageable
            );
        }

        return tenants.map(tenantMapper::toResponse);
    }

    @Transactional
    public TenantResponse updateTenant(
            UUID tenantId,
            UpdateTenantRequest request
    ) {

        // Step 1: Find existing tenant
        Tenant tenant = findTenantOrThrow(tenantId);

        // Step 2: Validate new slug if changed
        if (!tenant.getSlug().equals(request.slug())) {

            if (tenantRepository.existsBySlug(request.slug())) {

                throw new DuplicateTenantSlugException(
                        request.slug()
                );
            }
        }

        // Step 3: Update managed entity
        tenantMapper.updateEntity(tenant, request);

        // Step 4: Flush changes and check constraints
        Tenant updatedTenant = saveTenant(tenant);

        // Step 5: Return response
        return tenantMapper.toResponse(updatedTenant);
    }

    @Transactional
    public TenantResponse updateTenantStatus(
            UUID tenantId,
            UpdateTenantStatusRequest request
    ) {

        // Step 1: Find existing tenant
        Tenant tenant = findTenantOrThrow(tenantId);

        // Step 2: Change status
        tenant.changeStatus(request.status());

        // Step 3: Flush changes
        Tenant updatedTenant =
                tenantRepository.saveAndFlush(tenant);

        // Step 4: Return response
        return tenantMapper.toResponse(updatedTenant);
    }
}