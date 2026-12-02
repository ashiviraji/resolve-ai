package com.resolveai.backend.common.exception;

import com.resolveai.backend.common.constant.ErrorCode;
import com.resolveai.backend.common.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler
        extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException exception,
            HttpServletRequest request) {

        ErrorCode errorCode = exception.getErrorCode();

        log.warn("Business exception: {}", errorCode.name());

        ErrorResponse response = buildErrorResponse(
                errorCode,
                exception.getMessage(),
                request.getRequestURI(),
                null
        );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(response);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                ));

        ErrorCode errorCode = ErrorCode.VALIDATION_ERROR;

        ErrorResponse response = buildErrorResponse(
                errorCode,
                errorCode.getMessage(),
                request.getDescription(false)
                        .replaceFirst("^uri=", ""),
                errors
        );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception exception,
            HttpServletRequest request) {

        log.error("Unexpected application error", exception);

        ErrorCode errorCode = ErrorCode.INTERNAL_SERVER_ERROR;

        ErrorResponse response = buildErrorResponse(
                errorCode,
                errorCode.getMessage(),
                request.getRequestURI(),
                null
        );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(response);
    }

    private ErrorResponse buildErrorResponse(
            ErrorCode errorCode,
            String message,
            String path,
            Map<String, String> errors) {

        return ErrorResponse.builder()
                .success(false)
                .status(errorCode.getStatus().value())
                .errorCode(errorCode.name())
                .message(message)
                .path(path)
                .timestamp(Instant.now())
                .errors(errors)
                .build();
    }
}