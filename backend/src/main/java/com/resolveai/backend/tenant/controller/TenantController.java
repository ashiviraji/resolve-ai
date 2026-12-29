package com.resolveai.backend.tenant.controller;

import com.resolveai.backend.common.response.ApiResponse;
import com.resolveai.backend.common.response.PageResponse;
import com.resolveai.backend.common.util.PaginationUtils;
import com.resolveai.backend.tenant.dto.CreateTenantRequest;
import com.resolveai.backend.tenant.dto.TenantResponse;
import com.resolveai.backend.tenant.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.resolveai.backend.tenant.enums.TenantStatus;
import java.util.Set;
import java.util.UUID;
import java.net.URI;

import com.resolveai.backend.tenant.dto.UpdateTenantRequest;
import com.resolveai.backend.tenant.dto.UpdateTenantStatusRequest;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;

@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of(
                    "id",
                    "name",
                    "slug",
                    "status",
                    "createdAt",
                    "updatedAt"
            );

    @PostMapping
    public ResponseEntity<ApiResponse<TenantResponse>> createTenant(
            @Valid @RequestBody CreateTenantRequest request
    ) {

        // Step 1: Delegate to service layer
        TenantResponse tenant = tenantService.createTenant(request);

        // Step 2: Build the URI of the created resource
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(tenant.id())
                .toUri();

        // Step 3: Construct the standard API response
        ApiResponse<TenantResponse> response =
                ApiResponse.success(
                        "Tenant created successfully",
                        tenant
                );

        // Step 4: Return HTTP 201 Created
        return ResponseEntity
                .created(location)
                .body(response);
    }


    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<TenantResponse>>>
    getAllTenants(

            @RequestParam(
                    name = "page",
                    defaultValue = "0"
            ) int page,

            @RequestParam(
                    name = "size",
                    defaultValue = "20"
            ) int size,

            @RequestParam(
                    name = "status",
                    required = false
            ) TenantStatus status,

            @RequestParam(
                    name = "sortBy",
                    defaultValue = "createdAt"
            ) String sortBy,

            @RequestParam(
                    name = "sortDirection",
                    defaultValue = "desc"
            ) String sortDirection

    ) {

        // Step 1: Validate and construct pagination
        Pageable pageable = PaginationUtils.createPageable(
                page,
                size,
                sortBy,
                sortDirection,
                ALLOWED_SORT_FIELDS
        );

        // Step 2: Retrieve tenants through service layer
        Page<TenantResponse> tenants =
                tenantService.getAllTenants(status, pageable);

        // Step 3: Convert Spring Page into custom response
        PageResponse<TenantResponse> pageResponse =
                PageResponse.from(tenants);

        // Step 4: Return standard API response
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Tenants retrieved successfully",
                        pageResponse
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TenantResponse>> getTenantById(
            @PathVariable("id") UUID id
    ) {

        // Step 1: Retrieve tenant from service layer
        TenantResponse tenant = tenantService.getTenantById(id);

        // Step 2: Construct standard API response
        ApiResponse<TenantResponse> response =
                ApiResponse.success(
                        "Tenant retrieved successfully",
                        tenant
                );

        // Step 3: Return HTTP 200 OK
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TenantResponse>> updateTenant(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateTenantRequest request
    ) {

        TenantResponse tenant =
                tenantService.updateTenant(id, request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Tenant updated successfully",
                        tenant
                )
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TenantResponse>> updateTenantStatus(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateTenantStatusRequest request
    ) {

        TenantResponse tenant =
                tenantService.updateTenantStatus(id, request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Tenant status updated successfully",
                        tenant
                )
        );
    }
}