package com.resolveai.backend.common.utils;

import com.resolveai.backend.common.constant.ErrorCode;
import com.resolveai.backend.common.exception.BusinessException;

import com.resolveai.backend.common.util.PaginationUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaginationUtilsTest {

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of(
                    "id",
                    "name",
                    "slug",
                    "status",
                    "createdAt",
                    "updatedAt"
            );

    // Test 1: Valid pagination parameters

    @Test
    void shouldCreatePageableWithValidParameters() {

        Pageable pageable = PaginationUtils.createPageable(
                2,
                10,
                "createdAt",
                "desc",
                ALLOWED_SORT_FIELDS
        );

        assertThat(pageable.getPageNumber())
                .isEqualTo(2);

        assertThat(pageable.getPageSize())
                .isEqualTo(10);

        assertThat(pageable.getOffset())
                .isEqualTo(20L);

        assertThat(pageable.getSort().getOrderFor("createdAt"))
                .isNotNull();

        assertThat(
                pageable.getSort()
                        .getOrderFor("createdAt")
                        .getDirection()
        ).isEqualTo(Sort.Direction.DESC);
    }


    // Test 2: Accept first page

    @Test
    void shouldAcceptFirstPage() {

        Pageable pageable = PaginationUtils.createPageable(
                0,
                20,
                "name",
                "asc",
                ALLOWED_SORT_FIELDS
        );

        assertThat(pageable.getPageNumber())
                .isZero();

        assertThat(pageable.getOffset())
                .isZero();
    }


    // Test 3: Accept valid page sizes

    @ParameterizedTest
    @ValueSource(ints = {1, 20, 100})
    void shouldAcceptValidPageSizes(int size) {

        Pageable pageable = PaginationUtils.createPageable(
                0,
                size,
                "name",
                "asc",
                ALLOWED_SORT_FIELDS
        );

        assertThat(pageable.getPageSize())
                .isEqualTo(size);
    }


    // Test 4: Reject negative page numbers

    @ParameterizedTest
    @ValueSource(ints = {-1, -10})
    void shouldRejectNegativePageNumber(int page) {

        assertThatThrownBy(() ->
                PaginationUtils.createPageable(
                        page,
                        20,
                        "name",
                        "asc",
                        ALLOWED_SORT_FIELDS
                )
        )
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> {

                            assertThat(exception.getErrorCode())
                                    .isEqualTo(ErrorCode.BAD_REQUEST);

                            assertThat(exception.getMessage())
                                    .isEqualTo(
                                            "Page number must be greater than or equal to 0"
                                    );
                        }
                );
    }


    // Test 5: Reject invalid page sizes

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 101, 1000000})
    void shouldRejectInvalidPageSizes(int size) {

        assertThatThrownBy(() ->
                PaginationUtils.createPageable(
                        0,
                        size,
                        "name",
                        "asc",
                        ALLOWED_SORT_FIELDS
                )
        )
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> {

                            assertThat(exception.getErrorCode())
                                    .isEqualTo(ErrorCode.BAD_REQUEST);

                            assertThat(exception.getMessage())
                                    .isEqualTo(
                                            "Page size must be between 1 and 100"
                                    );
                        }
                );
    }


    // Test 6: Accept allowed sorting fields

    @ParameterizedTest
    @ValueSource(strings = {
            "id",
            "name",
            "slug",
            "status",
            "createdAt",
            "updatedAt"
    })
    void shouldAcceptAllowedSortingFields(String sortBy) {

        Pageable pageable = PaginationUtils.createPageable(
                0,
                20,
                sortBy,
                "asc",
                ALLOWED_SORT_FIELDS
        );

        assertThat(pageable.getSort().getOrderFor(sortBy))
                .isNotNull();
    }


    // Test 7: Reject invalid sorting fields

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "unknownField",
            "created_at",
            "password"
    })
    void shouldRejectInvalidSortingFields(String sortBy) {

        assertThatThrownBy(() ->
                PaginationUtils.createPageable(
                        0,
                        20,
                        sortBy,
                        "asc",
                        ALLOWED_SORT_FIELDS
                )
        )
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> {

                            assertThat(exception.getErrorCode())
                                    .isEqualTo(ErrorCode.BAD_REQUEST);

                            assertThat(exception.getMessage())
                                    .isEqualTo(
                                            "Invalid sorting field: " + sortBy
                                    );
                        }
                );
    }


    // Test 8: Support ascending sorting

    @ParameterizedTest
    @ValueSource(strings = {"asc", "ASC", "Asc"})
    void shouldSupportAscendingDirection(String direction) {

        Pageable pageable = PaginationUtils.createPageable(
                0,
                20,
                "name",
                direction,
                ALLOWED_SORT_FIELDS
        );

        assertThat(
                pageable.getSort()
                        .getOrderFor("name")
                        .getDirection()
        ).isEqualTo(Sort.Direction.ASC);
    }


    // Test 9: Support descending sorting

    @ParameterizedTest
    @ValueSource(strings = {"desc", "DESC", "Desc"})
    void shouldSupportDescendingDirection(String direction) {

        Pageable pageable = PaginationUtils.createPageable(
                0,
                20,
                "name",
                direction,
                ALLOWED_SORT_FIELDS
        );

        assertThat(
                pageable.getSort()
                        .getOrderFor("name")
                        .getDirection()
        ).isEqualTo(Sort.Direction.DESC);
    }


    // Test 10: Reject invalid sorting directions

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "random",
            "ascending",
            "descending"
    })
    void shouldRejectInvalidSortingDirection(String direction) {

        assertThatThrownBy(() ->
                PaginationUtils.createPageable(
                        0,
                        20,
                        "name",
                        direction,
                        ALLOWED_SORT_FIELDS
                )
        )
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> {

                            assertThat(exception.getErrorCode())
                                    .isEqualTo(ErrorCode.BAD_REQUEST);

                            assertThat(exception.getMessage())
                                    .isEqualTo(
                                            "Sort direction must be asc or desc"
                                    );
                        }
                );
    }


    // Test 11: Add deterministic secondary sorting

    @Test
    void shouldAddIdAsSecondarySortingField() {

        Pageable pageable = PaginationUtils.createPageable(
                0,
                20,
                "createdAt",
                "desc",
                ALLOWED_SORT_FIELDS
        );

        assertThat(pageable.getSort())
                .containsExactly(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.asc("id")
                );
    }


    // Test 12: Prevent duplicate ID sorting

    @Test
    void shouldNotDuplicateSortingWhenSortById() {

        Pageable pageable = PaginationUtils.createPageable(
                0,
                20,
                "id",
                "desc",
                ALLOWED_SORT_FIELDS
        );

        assertThat(pageable.getSort())
                .containsExactly(
                        Sort.Order.desc("id")
                );
    }
}