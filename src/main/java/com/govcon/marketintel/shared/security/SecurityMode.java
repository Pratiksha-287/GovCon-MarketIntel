package com.govcon.marketintel.shared.security;

/**
 * GATEWAY_ONLY (current): the gateway already validated the user; this backend trusts requests carrying the
 * gateway secret, still issues auth_token/refresh_token for the gateway, and returns the same data to everyone.
 * TOKEN (future): backend also validates tokens and restricts data per account.
 */
public enum SecurityMode {
    GATEWAY_ONLY, TOKEN
}
