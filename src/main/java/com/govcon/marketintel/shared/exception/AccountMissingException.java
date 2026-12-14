package com.govcon.marketintel.shared.exception;

/** The token is valid but carries no usable account claim: the caller must see no data. */
public class AccountMissingException extends RuntimeException {
    public AccountMissingException() {
        super("No account is assigned to this user");
    }
}
