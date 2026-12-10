
package com.resolveai.backend;

import com.resolveai.backend.config.PostgresTestContainerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(PostgresTestContainerConfig.class)
class BackendApplicationTests {

    @Test
    void contextLoads() {
    }
}
