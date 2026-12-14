package com.govcon.marketintel.shared.exception;

/** A token (e.g. a refresh token) is unknown, expired, revoked or malformed. Always answered with 401. */
public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException() {
        super("Invalid or expired token");
    }
}
