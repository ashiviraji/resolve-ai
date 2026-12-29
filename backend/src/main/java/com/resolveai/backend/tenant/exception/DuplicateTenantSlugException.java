package com.resolveai.backend.tenant.exception;

import com.resolveai.backend.common.constant.ErrorCode;
import com.resolveai.backend.common.exception.BusinessException;

public class DuplicateTenantSlugException
        extends BusinessException {

    public DuplicateTenantSlugException(String slug) {

        super(
                ErrorCode.DUPLICATE_TENANT_SLUG,
                "Tenant slug already exists: " + slug
        );
    }

    public DuplicateTenantSlugException(
            String slug,
            Throwable cause
    ) {

        super(
                ErrorCode.DUPLICATE_TENANT_SLUG,
                "Tenant slug already exists: " + slug,
                cause
        );
    }
}