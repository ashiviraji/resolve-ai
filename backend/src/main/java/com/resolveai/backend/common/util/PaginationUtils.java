package com.resolveai.backend.common.util;

import com.resolveai.backend.common.constant.ErrorCode;
import com.resolveai.backend.common.exception.BusinessException;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class PaginationUtils {

    private static final int MAX_PAGE_SIZE = 100;

    private PaginationUtils() {
    }

    public static Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String sortDirection,
            Set<String> allowedSortFields
    ) {

        // Step 1: Validate page number
        if (page < 0) {
            throw new BusinessException(
                    ErrorCode.BAD_REQUEST,
                    "Page number must be greater than or equal to 0"
            );
        }

        // Step 2: Validate page size
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BusinessException(
                    ErrorCode.BAD_REQUEST,
                    "Page size must be between 1 and "
                            + MAX_PAGE_SIZE
            );
        }

        // Step 3: Validate sorting field
        if (sortBy == null ||
                !allowedSortFields.contains(sortBy)) {

            throw new BusinessException(
                    ErrorCode.BAD_REQUEST,
                    "Invalid sorting field: " + sortBy
            );
        }

        // Step 4: Validate sorting direction
        Sort.Direction direction;

        if ("asc".equalsIgnoreCase(sortDirection)) {

            direction = Sort.Direction.ASC;

        } else if ("desc".equalsIgnoreCase(sortDirection)) {

            direction = Sort.Direction.DESC;

        } else {

            throw new BusinessException(
                    ErrorCode.BAD_REQUEST,
                    "Sort direction must be asc or desc"
            );
        }

        // Step 5: Construct primary sorting configuration
        Sort sort = Sort.by(direction, sortBy);

// Step 6: Add deterministic secondary sorting
        if (!"id".equals(sortBy)) {

            sort = sort.and(
                    Sort.by(Sort.Direction.ASC, "id")
            );
        }

// Step 7: Construct Pageable
        return PageRequest.of(page, size, sort);
    }
}