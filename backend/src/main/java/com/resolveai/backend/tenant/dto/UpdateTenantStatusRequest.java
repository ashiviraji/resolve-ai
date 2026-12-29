
package com.resolveai.backend.tenant.dto;

import com.resolveai.backend.tenant.enums.TenantStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTenantStatusRequest(

        @NotNull(message = "Tenant status is required")
        TenantStatus status

) {
}
