package com.govcon.marketintel.shared.response;

import java.time.LocalDateTime;

/** Standard error body returned by the exception handler. */
public record ErrorResponse(LocalDateTime timestamp, int status, String errorCode, String message, String path) {

    public static ErrorResponse of(int status, String errorCode, String message, String path) {
        return new ErrorResponse(LocalDateTime.now(), status, errorCode, message, path);
    }
}
