package com.govcon.marketintel.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Tokens returned to React. React stores auth_token for API calls and refresh_token for renewal. */
public record TokenResponse(
        @JsonProperty("auth_token") String authToken,
        @JsonProperty("refresh_token") String refreshToken,
        @JsonProperty("token_type") String tokenType,
        @JsonProperty("expires_in") long expiresIn,
        @JsonProperty("refresh_expires_in") long refreshExpiresIn) {
}
