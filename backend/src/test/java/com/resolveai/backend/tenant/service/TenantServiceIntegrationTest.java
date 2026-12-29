package com.resolveai.backend.tenant.service;

import com.resolveai.backend.config.PostgresTestContainerConfig;
import com.resolveai.backend.tenant.dto.*;
import com.resolveai.backend.tenant.entity.Tenant;
import com.resolveai.backend.tenant.enums.TenantStatus;
import com.resolveai.backend.tenant.exception.*;
import com.resolveai.backend.tenant.repository.TenantRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@Import(PostgresTestContainerConfig.class)
class TenantServiceIntegrationTest {

    @Autowired
    private TenantService tenantService;

    @Autowired
    private TenantRepository tenantRepository;

    @BeforeEach
    void setUp() {
        tenantRepository.deleteAllInBatch();
    }

    @AfterEach
    void cleanUp() {
        tenantRepository.deleteAllInBatch();
    }

    @Autowired
    private PlatformTransactionManager transactionManager;


    @Test
    void shouldCreateAndPersistTenantSuccessfully() {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "ABC Technologies",
                        "abc-technologies"
                );

        // Act
        TenantResponse response =
                tenantService.createTenant(request);

        // Assert response
        assertThat(response.id()).isNotNull();

        assertThat(response.name())
                .isEqualTo("ABC Technologies");

        assertThat(response.slug())
                .isEqualTo("abc-technologies");

        assertThat(response.status())
                .isEqualTo(TenantStatus.ACTIVE);

        assertThat(response.createdAt()).isNotNull();

        assertThat(response.updatedAt())
                .isEqualTo(response.createdAt());

        // Verify actual database record
        Tenant persistedTenant = tenantRepository
                .findById(response.id())
                .orElseThrow();

        assertThat(persistedTenant.getId())
                .isEqualTo(response.id());

        assertThat(persistedTenant.getName())
                .isEqualTo(request.name());

        assertThat(persistedTenant.getSlug())
                .isEqualTo(request.slug());

        assertThat(persistedTenant.getStatus())
                .isEqualTo(TenantStatus.ACTIVE);

        assertThat(tenantRepository.count())
                .isEqualTo(1);
    }

    @Test
    void shouldRejectDuplicateTenantCreation() {

        // Arrange
        CreateTenantRequest firstRequest =
                new CreateTenantRequest(
                        "First Company",
                        "duplicate-company"
                );

        tenantService.createTenant(firstRequest);

        CreateTenantRequest secondRequest =
                new CreateTenantRequest(
                        "Second Company",
                        "duplicate-company"
                );

        // Act and Assert
        assertThatThrownBy(() ->
                tenantService.createTenant(secondRequest)
        )
                .isInstanceOf(DuplicateTenantSlugException.class)
                .hasMessageContaining("duplicate-company");

        // Verify database state
        assertThat(tenantRepository.count())
                .isEqualTo(1);

        Tenant existingTenant = tenantRepository
                .findBySlug("duplicate-company")
                .orElseThrow();

        assertThat(existingTenant.getName())
                .isEqualTo("First Company");
    }

    @Test
    void shouldRetrieveExistingTenantById() {

        // Arrange
        TenantResponse createdTenant =
                tenantService.createTenant(
                        new CreateTenantRequest(
                                "Banking Solutions",
                                "banking-solutions"
                        )
                );

        // Act
        TenantResponse response =
                tenantService.getTenantById(
                        createdTenant.id()
                );

        // Assert
        assertThat(response.id())
                .isEqualTo(createdTenant.id());

        assertThat(response.name())
                .isEqualTo("Banking Solutions");

        assertThat(response.slug())
                .isEqualTo("banking-solutions");

        assertThat(response.status())
                .isEqualTo(TenantStatus.ACTIVE);

        assertThat(response.createdAt()).isNotNull();

        assertThat(response.updatedAt()).isNotNull();
    }

    @Test
    void shouldRejectNonexistentTenantRetrieval() {

        // Arrange
        UUID nonexistentId = UUID.randomUUID();

        // Act and Assert
        assertThatThrownBy(() ->
                tenantService.getTenantById(nonexistentId)
        )
                .isInstanceOf(TenantNotFoundException.class)
                .hasMessageContaining(
                        nonexistentId.toString()
                );

        assertThat(tenantRepository.count())
                .isZero();
    }

    @Test
    void shouldRetrievePaginatedTenants() {

        // Arrange
        for (int i = 1; i <= 5; i++) {

            tenantService.createTenant(
                    new CreateTenantRequest(
                            "Company " + i,
                            "company-" + i
                    )
            );
        }

        PageRequest pageable = PageRequest.of(
                0,
                2,
                Sort.by("slug").ascending()
        );

        // Act
        Page<TenantResponse> result =
                tenantService.getAllTenants(
                        null,
                        pageable
                );

        // Assert
        assertThat(result.getContent())
                .hasSize(2);

        assertThat(result.getTotalElements())
                .isEqualTo(5);

        assertThat(result.getTotalPages())
                .isEqualTo(3);

        assertThat(result.getNumber())
                .isZero();

        assertThat(result.hasNext())
                .isTrue();

        assertThat(result.hasPrevious())
                .isFalse();

        assertThat(result.getContent())
                .extracting(TenantResponse::slug)
                .containsExactly(
                        "company-1",
                        "company-2"
                );
    }

    @Test
    void shouldFilterTenantsByStatus() {

        // Arrange
        TenantResponse activeTenant =
                tenantService.createTenant(
                        new CreateTenantRequest(
                                "Active Company",
                                "active-company"
                        )
                );

        TenantResponse suspendedTenant =
                tenantService.createTenant(
                        new CreateTenantRequest(
                                "Suspended Company",
                                "suspended-company"
                        )
                );

        TenantResponse inactiveTenant =
                tenantService.createTenant(
                        new CreateTenantRequest(
                                "Inactive Company",
                                "inactive-company"
                        )
                );

        tenantService.updateTenantStatus(
                suspendedTenant.id(),
                new UpdateTenantStatusRequest(
                        TenantStatus.SUSPENDED
                )
        );

        tenantService.updateTenantStatus(
                inactiveTenant.id(),
                new UpdateTenantStatusRequest(
                        TenantStatus.INACTIVE
                )
        );

        // Act
        Page<TenantResponse> result =
                tenantService.getAllTenants(
                        TenantStatus.ACTIVE,
                        PageRequest.of(0, 10)
                );

        // Assert
        assertThat(result.getContent())
                .hasSize(1);

        assertThat(result.getTotalElements())
                .isEqualTo(1);

        assertThat(result.getContent())
                .extracting(TenantResponse::id)
                .containsExactly(activeTenant.id());

        assertThat(result.getContent())
                .allMatch(tenant ->
                        tenant.status() == TenantStatus.ACTIVE
                );

        assertThat(tenantRepository.count())
                .isEqualTo(3);
    }


    @Test
    void shouldUpdateTenantDetailsSuccessfully() {

        // Arrange
        TenantResponse createdTenant =
                tenantService.createTenant(
                        new CreateTenantRequest(
                                "ABC Company",
                                "abc-company"
                        )
                );

        Tenant originalTenant = tenantRepository
                .findById(createdTenant.id())
                .orElseThrow();

        Instant originalCreatedAt =
                originalTenant.getCreatedAt();

        Instant originalUpdatedAt =
                originalTenant.getUpdatedAt();

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "XYZ Technologies",
                        "xyz-technologies"
                );

        // Act
        TenantResponse response =
                tenantService.updateTenant(
                        createdTenant.id(),
                        request
                );

        // Assert response
        assertThat(response.id())
                .isEqualTo(createdTenant.id());

        assertThat(response.name())
                .isEqualTo("XYZ Technologies");

        assertThat(response.slug())
                .isEqualTo("xyz-technologies");

        // Verify database state
        Tenant updatedTenant = tenantRepository
                .findById(createdTenant.id())
                .orElseThrow();

        assertThat(updatedTenant.getName())
                .isEqualTo("XYZ Technologies");

        assertThat(updatedTenant.getSlug())
                .isEqualTo("xyz-technologies");

        assertThat(updatedTenant.getCreatedAt())
                .isEqualTo(originalCreatedAt);

        assertThat(updatedTenant.getUpdatedAt())
                .isAfterOrEqualTo(originalUpdatedAt);

        assertThat(tenantRepository
                .findBySlug("abc-company"))
                .isEmpty();

        assertThat(tenantRepository.count())
                .isEqualTo(1);
    }


    @Test
    void shouldUpdateTenantWithUnchangedSlug() {

        // Arrange
        TenantResponse createdTenant =
                tenantService.createTenant(
                        new CreateTenantRequest(
                                "ABC Company",
                                "abc-company"
                        )
                );

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "ABC Technologies",
                        "abc-company"
                );

        // Act
        TenantResponse response =
                tenantService.updateTenant(
                        createdTenant.id(),
                        request
                );

        // Assert
        assertThat(response.id())
                .isEqualTo(createdTenant.id());

        assertThat(response.name())
                .isEqualTo("ABC Technologies");

        assertThat(response.slug())
                .isEqualTo("abc-company");

        Tenant persistedTenant = tenantRepository
                .findById(createdTenant.id())
                .orElseThrow();

        assertThat(persistedTenant.getName())
                .isEqualTo("ABC Technologies");

        assertThat(persistedTenant.getSlug())
                .isEqualTo("abc-company");

        assertThat(tenantRepository.count())
                .isEqualTo(1);
    }


    @Test
    void shouldRejectUpdateWithDuplicateSlug() {

        // Arrange
        TenantResponse firstTenant =
                tenantService.createTenant(
                        new CreateTenantRequest(
                                "ABC Company",
                                "abc-company"
                        )
                );

        TenantResponse secondTenant =
                tenantService.createTenant(
                        new CreateTenantRequest(
                                "XYZ Company",
                                "xyz-company"
                        )
                );

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "Updated ABC Company",
                        "xyz-company"
                );

        // Act and Assert
        assertThatThrownBy(() ->
                tenantService.updateTenant(
                        firstTenant.id(),
                        request
                )
        )
                .isInstanceOf(
                        DuplicateTenantSlugException.class
                )
                .hasMessageContaining("xyz-company");

        // Verify first tenant remains unchanged
        Tenant persistedFirstTenant = tenantRepository
                .findById(firstTenant.id())
                .orElseThrow();

        assertThat(persistedFirstTenant.getName())
                .isEqualTo("ABC Company");

        assertThat(persistedFirstTenant.getSlug())
                .isEqualTo("abc-company");

        // Verify second tenant remains unchanged
        Tenant persistedSecondTenant = tenantRepository
                .findById(secondTenant.id())
                .orElseThrow();

        assertThat(persistedSecondTenant.getName())
                .isEqualTo("XYZ Company");

        assertThat(persistedSecondTenant.getSlug())
                .isEqualTo("xyz-company");

        assertThat(tenantRepository.count())
                .isEqualTo(2);
    }


    @Test
    void shouldPersistTenantStatusChange() {

        // Arrange
        TenantResponse createdTenant =
                tenantService.createTenant(
                        new CreateTenantRequest(
                                "ABC Company",
                                "abc-company"
                        )
                );

        UpdateTenantStatusRequest request =
                new UpdateTenantStatusRequest(
                        TenantStatus.SUSPENDED
                );

        // Act
        TenantResponse response =
                tenantService.updateTenantStatus(
                        createdTenant.id(),
                        request
                );

        // Assert response
        assertThat(response.status())
                .isEqualTo(TenantStatus.SUSPENDED);

        // Verify database state
        Tenant persistedTenant = tenantRepository
                .findById(createdTenant.id())
                .orElseThrow();

        assertThat(persistedTenant.getStatus())
                .isEqualTo(TenantStatus.SUSPENDED);

        assertThat(persistedTenant.getName())
                .isEqualTo("ABC Company");

        assertThat(persistedTenant.getSlug())
                .isEqualTo("abc-company");

        assertThat(tenantRepository.count())
                .isEqualTo(1);
    }

    @Test
    void shouldRollbackTransactionWhenTenantCreationFails() {

        // Arrange
        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        CreateTenantRequest firstRequest =
                new CreateTenantRequest(
                        "First Company",
                        "rollback-company"
                );

        CreateTenantRequest secondRequest =
                new CreateTenantRequest(
                        "Second Company",
                        "rollback-company"
                );

        // Act and Assert
        assertThatThrownBy(() ->

                transactionTemplate.executeWithoutResult(
                        transactionStatus -> {

                            tenantService.createTenant(
                                    firstRequest
                            );

                            // Verify first insert occurred
                            assertThat(tenantRepository.count())
                                    .isEqualTo(1);

                            // This operation fails
                            tenantService.createTenant(
                                    secondRequest
                            );
                        }
                )

        ).isInstanceOf(
                DuplicateTenantSlugException.class
        );

        // Verify transaction rollback
        assertThat(tenantRepository.count())
                .isZero();

        assertThat(tenantRepository
                .findBySlug("rollback-company"))
                .isEmpty();
    }



    private String createTenantConcurrently(
            CreateTenantRequest request,
            CountDownLatch readyLatch,
            CountDownLatch startLatch
    ) throws InterruptedException {

        // Signal that this thread is ready
        readyLatch.countDown();

        // Wait until both threads can start
        if (!startLatch.await(10, TimeUnit.SECONDS)) {

            throw new IllegalStateException(
                    "Timed out waiting for start signal"
            );
        }

        try {

            tenantService.createTenant(request);

            return "SUCCESS";

        } catch (DuplicateTenantSlugException exception) {

            return "DUPLICATE";
        }
    }


    @Test
    void shouldPreventConcurrentDuplicateTenantCreation()
            throws Exception {

        // Arrange
        ExecutorService executorService =
                Executors.newFixedThreadPool(2);

        CountDownLatch readyLatch =
                new CountDownLatch(2);

        CountDownLatch startLatch =
                new CountDownLatch(1);

        CreateTenantRequest firstRequest =
                new CreateTenantRequest(
                        "First Company",
                        "concurrent-company"
                );

        CreateTenantRequest secondRequest =
                new CreateTenantRequest(
                        "Second Company",
                        "concurrent-company"
                );

        try {

            // Submit first task
            Future<String> firstFuture =
                    executorService.submit(() ->
                            createTenantConcurrently(
                                    firstRequest,
                                    readyLatch,
                                    startLatch
                            )
                    );

            // Submit second task
            Future<String> secondFuture =
                    executorService.submit(() ->
                            createTenantConcurrently(
                                    secondRequest,
                                    readyLatch,
                                    startLatch
                            )
                    );

            // Wait until both threads are ready
            assertThat(
                    readyLatch.await(
                            10,
                            TimeUnit.SECONDS
                    )
            ).isTrue();

            // Release both threads
            startLatch.countDown();

            // Retrieve results
            String firstResult =
                    firstFuture.get(
                            15,
                            TimeUnit.SECONDS
                    );

            String secondResult =
                    secondFuture.get(
                            15,
                            TimeUnit.SECONDS
                    );

            // Assert
            assertThat(List.of(firstResult, secondResult))
                    .containsExactlyInAnyOrder(
                            "SUCCESS",
                            "DUPLICATE"
                    );

            // Verify database state
            assertThat(tenantRepository.count())
                    .isEqualTo(1);

            Tenant persistedTenant = tenantRepository
                    .findBySlug("concurrent-company")
                    .orElseThrow();

            assertThat(persistedTenant.getName())
                    .isIn(
                            "First Company",
                            "Second Company"
                    );

        } finally {

            startLatch.countDown();

            executorService.shutdownNow();

            assertThat(
                    executorService.awaitTermination(
                            15,
                            TimeUnit.SECONDS
                    )
            ).isTrue();
        }
    }



}