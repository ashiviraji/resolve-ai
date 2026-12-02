package com.resolveai.backend.common.exception;

import com.resolveai.backend.common.constant.ErrorCode;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String message) {
        super(ErrorCode.RESOURCE_NOT_FOUND, message);
    }

    public ResourceNotFoundException(String resourceName, Object id) {
        super(
                ErrorCode.RESOURCE_NOT_FOUND,
                String.format("%s not found with ID: %s", resourceName, id)
        );
    }
}