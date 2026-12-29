package com.resolveai.backend.common.exception;

import com.resolveai.backend.tenant.enums.TenantStatus;
import com.resolveai.backend.tenant.exception.DuplicateTenantSlugException;
import com.resolveai.backend.tenant.exception.TenantNotFoundException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // ==========================================
    // 1. Business Exception Tests
    // ==========================================

    @Test
    void shouldReturn404WhenResourceNotFound()
            throws Exception {

        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.errorCode")
                        .value("RESOURCE_NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("Ticket not found"))
                .andExpect(jsonPath("$.path")
                        .value("/test/not-found"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldReturn404WhenTenantNotFound()
            throws Exception {

        UUID tenantId = UUID.randomUUID();

        mockMvc.perform(
                        get("/test/tenants/{id}", tenantId)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.errorCode")
                        .value("RESOURCE_NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("Tenant not found with ID: " + tenantId))
                .andExpect(jsonPath("$.path")
                        .value("/test/tenants/" + tenantId))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldReturn409WhenTenantSlugAlreadyExists()
            throws Exception {

        mockMvc.perform(get("/test/duplicate-slug"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.errorCode")
                        .value("DUPLICATE_TENANT_SLUG"))
                .andExpect(jsonPath("$.message")
                        .value("Tenant slug already exists: abc-company"))
                .andExpect(jsonPath("$.path")
                        .value("/test/duplicate-slug"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldNotExposeUnderlyingDatabaseException()
            throws Exception {

        mockMvc.perform(
                        get("/test/duplicate-slug-with-cause")
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.errorCode")
                        .value("DUPLICATE_TENANT_SLUG"))
                .andExpect(jsonPath("$.message")
                        .value("Tenant slug already exists: abc-company"))
                .andExpect(content().string(
                        not(containsString("uk_tenants_slug"))
                ))
                .andExpect(content().string(
                        not(containsString(
                                "DataIntegrityViolationException"
                        ))
                ));
    }

    // ==========================================
    // 2. Request Validation Tests
    // ==========================================

    @Test
    void shouldReturn400WhenValidationFails()
            throws Exception {

        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorCode")
                        .value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors.name")
                        .value("Name is required"))
                .andExpect(jsonPath("$.path")
                        .value("/test/validation"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==========================================
    // 3. Parameter Conversion Tests
    // ==========================================

    @Test
    void shouldReturn400WhenUuidIsInvalid()
            throws Exception {

        mockMvc.perform(
                        get("/test/tenants/invalid-uuid")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorCode")
                        .value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message")
                        .value("Invalid value for parameter 'id'"))
                .andExpect(jsonPath("$.path")
                        .value("/test/tenants/invalid-uuid"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldReturn400WhenEnumParameterIsInvalid()
            throws Exception {

        mockMvc.perform(
                        get("/test/tenant-status")
                                .param("status", "DELETED")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorCode")
                        .value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message")
                        .value("Invalid value for parameter 'status'"))
                .andExpect(jsonPath("$.path")
                        .value("/test/tenant-status"));
    }

    @Test
    void shouldReturn400WhenIntegerParameterIsInvalid()
            throws Exception {

        mockMvc.perform(
                        get("/test/pagination")
                                .param("page", "abc")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorCode")
                        .value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message")
                        .value("Invalid value for parameter 'page'"))
                .andExpect(jsonPath("$.path")
                        .value("/test/pagination"));
    }

    // ==========================================
    // 4. Request Body Deserialization Tests
    // ==========================================

    @Test
    void shouldReturn400WhenJsonIsMalformed()
            throws Exception {

        mockMvc.perform(
                        post("/test/validation")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "name": "ABC Company"
                                        """)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorCode")
                        .value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message")
                        .value(
                                "Request body is missing or contains invalid JSON or field values"
                        ))
                .andExpect(jsonPath("$.path")
                        .value("/test/validation"));
    }

    @Test
    void shouldReturn400WhenJsonEnumIsInvalid()
            throws Exception {

        mockMvc.perform(
                        post("/test/tenant-status")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "status": "DELETED"
                                        }
                                        """)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorCode")
                        .value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message")
                        .value(
                                "Request body is missing or contains invalid JSON or field values"
                        ))
                .andExpect(jsonPath("$.path")
                        .value("/test/tenant-status"));
    }

    @Test
    void shouldReturn400WhenRequestBodyIsMissing()
            throws Exception {

        mockMvc.perform(
                        post("/test/validation")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorCode")
                        .value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message")
                        .value(
                                "Request body is missing or contains invalid JSON or field values"
                        ))
                .andExpect(jsonPath("$.path")
                        .value("/test/validation"));
    }

    // ==========================================
    // 5. Unexpected Exception Tests
    // ==========================================

    @Test
    void shouldReturn500WhenUnexpectedErrorOccurs()
            throws Exception {

        mockMvc.perform(get("/test/error"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.errorCode")
                        .value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.message")
                        .value("An unexpected error occurred"))
                .andExpect(jsonPath("$.path")
                        .value("/test/error"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(content().string(
                        not(containsString("Unexpected test exception"))
                ))
                .andExpect(content().string(
                        not(containsString("RuntimeException"))
                ));
    }

    // ==========================================
    // 6. Test Controller
    // ==========================================

    @RestController
    @RequestMapping("/test")
    static class TestController {

        @GetMapping("/not-found")
        public void notFound() {

            throw new ResourceNotFoundException(
                    "Ticket not found"
            );
        }

        @GetMapping("/tenants/{id}")
        public void getTenant(
                @PathVariable("id") UUID id) {

            throw new TenantNotFoundException(id);
        }

        @PostMapping("/validation")
        public void validate(
                @Valid @RequestBody TestRequest request) {
        }

        @GetMapping("/error")
        public void unexpectedError() {

            throw new RuntimeException(
                    "Unexpected test exception"
            );
        }

        @GetMapping("/duplicate-slug")
        public void duplicateSlug() {

            throw new DuplicateTenantSlugException(
                    "abc-company"
            );
        }

        @GetMapping("/duplicate-slug-with-cause")
        public void duplicateSlugWithCause() {

            throw new DuplicateTenantSlugException(
                    "abc-company",
                    new DataIntegrityViolationException(
                            "Database constraint uk_tenants_slug violated"
                    )
            );
        }

        @GetMapping("/tenant-status")
        public void tenantStatus(
                @RequestParam("status") TenantStatus status) {
        }

        @GetMapping("/pagination")
        public void pagination(
                @RequestParam("page") int page) {
        }

        @PostMapping("/tenant-status")
        public void updateTenantStatus(
                @RequestBody TestStatusRequest request) {
        }
    }

    // ==========================================
    // 7. Test Request DTOs
    // ==========================================

    record TestRequest(
            @NotBlank(message = "Name is required")
            String name
    ) {}

    record TestStatusRequest(
            TenantStatus status
    ) {}
}