package com.resolveai.backend.tenant.exception;

import com.resolveai.backend.common.exception.ResourceNotFoundException;

import java.util.UUID;

public class TenantNotFoundException
        extends ResourceNotFoundException {

    public TenantNotFoundException(UUID tenantId) {

        super("Tenant", tenantId);
    }
}