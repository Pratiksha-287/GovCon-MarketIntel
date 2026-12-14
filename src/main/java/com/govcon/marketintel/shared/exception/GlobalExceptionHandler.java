package com.govcon.marketintel.shared.exception;

import com.govcon.marketintel.shared.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** One exception-to-response mapping for the whole application. Never leaks internals. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecordNotFoundException.class)
    ResponseEntity<ErrorResponse> notFound(RecordNotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage(), req);
    }

    @ExceptionHandler(InvalidFilterException.class)
    ResponseEntity<ErrorResponse> invalidFilter(InvalidFilterException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "INVALID_FILTER", ex.getMessage(), req);
    }

    @ExceptionHandler(InvalidSortException.class)
    ResponseEntity<ErrorResponse> invalidSort(InvalidSortException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "INVALID_SORT", ex.getMessage(), req);
    }

    /** Covers bean-validation failures and binding/type errors on the search parameters. */
    @ExceptionHandler(BindException.class)
    ResponseEntity<ErrorResponse> binding(BindException ex, HttpServletRequest req) {
        FieldError fe = ex.getBindingResult().getFieldError();
        String field = fe == null ? "request" : fe.getField();
        String message;
        if (fe == null) {
            message = "Invalid request";
        } else if ("typeMismatch".equals(fe.getCode())) {
            message = "Invalid value for '" + field + "'";
        } else {
            message = "'" + field + "' " + fe.getDefaultMessage();
        }
        String code = "INVALID_REQUEST";
        if (field.startsWith("filters") || field.equals("searchOperator") || field.equals("filterCombination")) {
            code = "INVALID_FILTER";
        } else if (field.startsWith("sort")) {
            code = "INVALID_SORT";
        }
        return build(HttpStatus.BAD_REQUEST, code, message, req);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ErrorResponse> typeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Invalid value for parameter '" + ex.getName() + "'", req);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<ErrorResponse> methodNotAllowed(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", "HTTP method not supported", req);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ErrorResponse> noResource(NoResourceFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND", "Resource not found", req);
    }

    @ExceptionHandler(AccountMissingException.class)
    ResponseEntity<ErrorResponse> noAccount(AccountMissingException ex, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "FORBIDDEN", ex.getMessage(), req);
    }

    @ExceptionHandler(InvalidTokenException.class)
    ResponseEntity<ErrorResponse> invalidToken(InvalidTokenException ex, HttpServletRequest req) {
        return build(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", ex.getMessage(), req);
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<ErrorResponse> database(DataAccessException ex, HttpServletRequest req) {
        log.error("Database error on {}", req.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "DATABASE_ERROR", "A database error occurred", req);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> unexpected(Exception ex, HttpServletRequest req) {
        log.error("Unexpected error on {}", req.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "An unexpected error occurred", req);
    }

    private static ResponseEntity<ErrorResponse> build(HttpStatus status, String code, String message, HttpServletRequest req) {
        return ResponseEntity.status(status).body(ErrorResponse.of(status.value(), code, message, req.getRequestURI()));
    }
}
