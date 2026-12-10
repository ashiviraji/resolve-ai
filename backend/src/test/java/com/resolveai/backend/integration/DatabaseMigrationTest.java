
package com.resolveai.backend.integration;

import com.resolveai.backend.config.PostgresTestContainerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(PostgresTestContainerConfig.class)
class DatabaseMigrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateTenantsTable() {

        Boolean tableExists = jdbcTemplate.queryForObject(
                """
                SELECT EXISTS (
                    SELECT 1
                    FROM information_schema.tables
                    WHERE table_schema = 'public'
                    AND table_name = 'tenants'
                )
                """,
                Boolean.class
        );

        assertThat(tableExists).isTrue();
    }

    @Test
    void shouldApplyFlywayMigrationSuccessfully() {

        Boolean migrationSuccess = jdbcTemplate.queryForObject(
                """
                SELECT success
                FROM flyway_schema_history
                WHERE version = '1'
                """,
                Boolean.class
        );

        assertThat(migrationSuccess).isTrue();
    }
}
