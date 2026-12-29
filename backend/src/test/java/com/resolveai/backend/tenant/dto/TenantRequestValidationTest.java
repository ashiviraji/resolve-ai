
package com.resolveai.backend.tenant.dto;

import com.resolveai.backend.tenant.enums.TenantStatus;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TenantRequestValidationTest {

    private static ValidatorFactory validatorFactory;

    private static Validator validator;

    @BeforeAll
    static void setUp() {

        validatorFactory =
                Validation.buildDefaultValidatorFactory();

        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {

        validatorFactory.close();
    }

    @Test
    void shouldAcceptValidCreateTenantRequest() {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "ABC Technologies",
                        "abc-technologies"
                );

        // Act
        Set<ConstraintViolation<CreateTenantRequest>> violations =
                validator.validate(request);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void shouldRejectBlankTenantName() {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "",
                        "abc-technologies"
                );

        // Act
        var violations = validator.validate(request);

        // Assert
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains("Tenant name is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void shouldRejectInvalidTenantNames(String name) {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        name,
                        "valid-slug"
                );

        // Act
        var violations = validator.validate(request);

        // Assert
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains("Tenant name is required");
    }

    @Test
    void shouldRejectTenantNameExceedingMaximumLength() {

        // Arrange
        String longName = "a".repeat(151);

        CreateTenantRequest request =
                new CreateTenantRequest(
                        longName,
                        "valid-slug"
                );

        // Act
        var violations = validator.validate(request);

        // Assert
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains(
                        "Tenant name must not exceed 150 characters"
                );
    }

    @Test
    void shouldAcceptTenantNameAtMaximumLength() {

        // Arrange
        String name = "a".repeat(150);

        CreateTenantRequest request =
                new CreateTenantRequest(
                        name,
                        "valid-slug"
                );

        // Act
        var violations = validator.validate(request);

        // Assert
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "abc",
            "abc-company",
            "company-123",
            "melbourne-healthcare",
            "123",
            "abc-123-company"
    })
    void shouldAcceptValidSlugFormats(String slug) {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "Valid Company",
                        slug
                );

        // Act
        var violations = validator.validate(request);

        // Assert
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ABC-Company",
            "abc company",
            "abc_company",
            "abc--company",
            "-abc-company",
            "abc-company-",
            "abc@company",
            "abc.company"
    })
    void shouldRejectInvalidSlugFormats(String slug) {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "Valid Company",
                        slug
                );

        // Act
        var violations = validator.validate(request);

        // Assert
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains(
                        "Slug must contain lowercase letters, numbers and single hyphens only"
                );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldRejectMissingSlug(String slug) {

        // Arrange
        CreateTenantRequest request =
                new CreateTenantRequest(
                        "Valid Company",
                        slug
                );

        // Act
        var violations = validator.validate(request);

        // Assert
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains("Tenant slug is required");
    }

    @Test
    void shouldRejectSlugExceedingMaximumLength() {

        CreateTenantRequest request =
                new CreateTenantRequest(
                        "Valid Company",
                        "a".repeat(101)
                );

        var violations = validator.validate(request);

        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains(
                        "Tenant slug must not exceed 100 characters"
                );
    }

    @Test
    void shouldAcceptSlugAtMaximumLength() {

        CreateTenantRequest request =
                new CreateTenantRequest(
                        "Valid Company",
                        "a".repeat(100)
                );

        var violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void shouldAcceptValidUpdateTenantRequest() {

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "Updated Company",
                        "updated-company"
                );

        var violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void shouldRejectInvalidUpdateTenantName() {

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "",
                        "updated-company"
                );

        var violations = validator.validate(request);

        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains("Tenant name is required");
    }

    @Test
    void shouldRejectInvalidUpdateTenantSlug() {

        UpdateTenantRequest request =
                new UpdateTenantRequest(
                        "Updated Company",
                        "INVALID_SLUG"
                );

        var violations = validator.validate(request);

        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains(
                        "Slug must contain lowercase letters, numbers and single hyphens only"
                );
    }

    @ParameterizedTest
    @EnumSource(TenantStatus.class)
    void shouldAcceptValidTenantStatus(TenantStatus status) {

        UpdateTenantStatusRequest request =
                new UpdateTenantStatusRequest(status);

        var violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void shouldRejectNullTenantStatus() {

        UpdateTenantStatusRequest request =
                new UpdateTenantStatusRequest(null);

        var violations = validator.validate(request);

        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains("Tenant status is required");
    }
}
