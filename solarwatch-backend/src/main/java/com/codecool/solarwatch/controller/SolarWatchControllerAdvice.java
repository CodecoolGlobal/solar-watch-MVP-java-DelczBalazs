package com.codecool.solarwatch.controller;

import com.codecool.solarwatch.exception.CityNotFoundException;
import com.codecool.solarwatch.exception.InvalidTimezoneException;
import com.codecool.solarwatch.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

/** Turns exceptions into one consistent JSON error body. */
@RestControllerAdvice
public class SolarWatchControllerAdvice {

    public record ApiError(
            Instant timestamp, int status, String error, String code, String message, String path
    ) {}

    @ExceptionHandler(CityNotFoundException.class)
    ResponseEntity<ApiError> handleCityNotFound(HttpServletRequest request, CityNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "CITY_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiError> handleResourceNotFound(HttpServletRequest request, ResourceNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidTimezoneException.class)
    ResponseEntity<ApiError> handleInvalidTimezone(HttpServletRequest request, InvalidTimezoneException ex) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_TIMEZONE", ex.getMessage(), request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiError> handleInvalidInput(HttpServletRequest request, IllegalArgumentException ex) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_INPUT", ex.getMessage(), request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    ResponseEntity<ApiError> handleMissingParameter(HttpServletRequest request,
                                                    MissingServletRequestParameterException ex) {
        return error(HttpStatus.BAD_REQUEST, "MISSING_PARAMETER", ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiError> handleTypeMismatch(HttpServletRequest request,
                                                MethodArgumentTypeMismatchException ex) {
        String rawValue = String.valueOf(ex.getValue()).strip();
        String message = "Invalid value for parameter '" + ex.getName() + "': " + rawValue;
        return error(HttpStatus.BAD_REQUEST, "TYPE_MISMATCH", message, request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> handleValidation(HttpServletRequest request, MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .sorted()
                .reduce((first, second) -> first + "; " + second)
                .orElse("Validation failed");
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", message, request);
    }

    /** OpenWeather or sunrise-sunset.org could not be reached. */
    @ExceptionHandler(RestClientException.class)
    ResponseEntity<ApiError> handleUpstreamFailure(HttpServletRequest request, RestClientException ex) {
        return error(HttpStatus.BAD_GATEWAY, "UPSTREAM_ERROR", "Failed to reach external API", request);
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ApiError> handleResponseStatus(HttpServletRequest request, ResponseStatusException ex) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return error(status, status.name(), ex.getReason(), request);
    }

    /** Security exceptions are rethrown so Spring Security answers with 401/403. */
    @ExceptionHandler({AuthenticationException.class, AccessDeniedException.class})
    void rethrowSecurityException(RuntimeException ex) {
        throw ex;
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> handleUnexpected(HttpServletRequest request, Exception ex) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Unexpected error occurred", request);
    }

    private ResponseEntity<ApiError> error(HttpStatus status, String code, String message,
                                           HttpServletRequest request) {
        ApiError body = new ApiError(
                Instant.now(), status.value(), status.getReasonPhrase(), code, message, request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}
