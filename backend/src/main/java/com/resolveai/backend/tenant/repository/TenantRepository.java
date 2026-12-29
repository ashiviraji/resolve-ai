package com.resolveai.backend.tenant.repository;

import com.resolveai.backend.tenant.entity.Tenant;
import com.resolveai.backend.tenant.enums.TenantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    Optional<Tenant> findBySlug(String slug);

    boolean existsBySlug(String slug);

    Page<Tenant> findAllByStatus(
            TenantStatus status,
            Pageable pageable
    );
}
