
package com.resolveai.backend.tenant.mapper;

import com.resolveai.backend.tenant.dto.CreateTenantRequest;
import com.resolveai.backend.tenant.dto.UpdateTenantRequest;
import com.resolveai.backend.tenant.dto.TenantResponse;
import com.resolveai.backend.tenant.entity.Tenant;

import org.springframework.stereotype.Component;

@Component
public class TenantMapper {

    public Tenant toEntity(CreateTenantRequest request) {

        return new Tenant(
                request.name(),
                request.slug()
        );
    }

    public TenantResponse toResponse(Tenant tenant) {

        return new TenantResponse(
                tenant.getId(),
                tenant.getName(),
                tenant.getSlug(),
                tenant.getStatus(),
                tenant.getCreatedAt(),
                tenant.getUpdatedAt()
        );
    }

    public void updateEntity(
            Tenant tenant,
            UpdateTenantRequest request
    ) {

        tenant.updateDetails(
                request.name(),
                request.slug()
        );
    }
}
