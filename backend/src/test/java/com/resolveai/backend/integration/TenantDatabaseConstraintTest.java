
package com.resolveai.backend.integration;

import com.resolveai.backend.config.PostgresTestContainerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(PostgresTestContainerConfig.class)
@Transactional
class TenantDatabaseConstraintTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldGenerateTenantIdAutomatically() {

        UUID tenantId = jdbcTemplate.queryForObject(
                """
                INSERT INTO tenants (name, slug)
                VALUES (?, ?)
                RETURNING id
                """,
                UUID.class,
                "Test Company",
                "test-company"
        );

        assertThat(tenantId).isNotNull();
    }

    @Test
    void shouldRejectDuplicateTenantSlug() {

        jdbcTemplate.update(
                """
                INSERT INTO tenants (name, slug)
                VALUES (?, ?)
                """,
                "Company One",
                "duplicate-slug"
        );

        assertThatThrownBy(() ->
                jdbcTemplate.update(
                        """
                        INSERT INTO tenants (name, slug)
                        VALUES (?, ?)
                        """,
                        "Company Two",
                        "duplicate-slug"
                )
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectInvalidTenantStatus() {

        assertThatThrownBy(() ->
                jdbcTemplate.update(
                        """
                        INSERT INTO tenants (name, slug, status)
                        VALUES (?, ?, ?)
                        """,
                        "Test Company",
                        "invalid-status-company",
                        "INVALID"
                )
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectNullTenantName() {

        assertThatThrownBy(() ->
                jdbcTemplate.update(
                        """
                        INSERT INTO tenants (name, slug)
                        VALUES (NULL, ?)
                        """,
                        "null-name-company"
                )
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAssignDefaultActiveStatus() {

        String status = jdbcTemplate.queryForObject(
                """
                INSERT INTO tenants (name, slug)
                VALUES (?, ?)
                RETURNING status
                """,
                String.class,
                "Active Company",
                "active-company"
        );

        assertThat(status).isEqualTo("ACTIVE");
    }

    @Test
    void shouldGenerateDefaultTimestamps() {

        Boolean timestampsExist = jdbcTemplate.queryForObject(
                """
                INSERT INTO tenants (name, slug)
                VALUES (?, ?)
                RETURNING
                    created_at IS NOT NULL
                    AND updated_at IS NOT NULL
                """,
                Boolean.class,
                "Timestamp Company",
                "timestamp-company"
        );

        assertThat(timestampsExist).isTrue();
    }
}
