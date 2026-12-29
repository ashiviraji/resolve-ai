
package com.resolveai.backend.tenant.dto;

import com.resolveai.backend.tenant.enums.TenantStatus;

import java.time.Instant;
import java.util.UUID;

public record TenantResponse(

        UUID id,

        String name,

        String slug,

        TenantStatus status,

        Instant createdAt,

        Instant updatedAt

) {
}
