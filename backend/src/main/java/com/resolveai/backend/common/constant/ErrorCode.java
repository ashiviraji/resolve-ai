package com.resolveai.backend.common.constant;

import org.springframework.http.HttpStatus;


public enum ErrorCode {

    VALIDATION_ERROR(
            HttpStatus.BAD_REQUEST,
            "Request validation failed"
    ),

    BAD_REQUEST(
            HttpStatus.BAD_REQUEST,
            "Invalid request"
    ),

    UNAUTHORIZED(
            HttpStatus.UNAUTHORIZED,
            "Authentication is required"
    ),

    ACCESS_DENIED(
            HttpStatus.FORBIDDEN,
            "Access denied"
    ),

    RESOURCE_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Requested resource was not found"
    ),

    RESOURCE_CONFLICT(
            HttpStatus.CONFLICT,
            "Resource already exists or conflicts"
    ),
    DUPLICATE_TENANT_SLUG(
            HttpStatus.CONFLICT,
            "Tenant slug already exists"
    ),

    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred"
    ),

    SERVICE_UNAVAILABLE(
            HttpStatus.SERVICE_UNAVAILABLE,
            "Service is temporarily unavailable"
    );



    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}