package com.resolveai.backend.common.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.Map;

@Getter
@Builder
public class ErrorResponse {

    private final boolean success;

    private final int status;

    private final String errorCode;

    private final String message;

    private final String path;

    private final Instant timestamp;

    private final Map<String, String> errors;
}