package com.govcon.marketintel.auth.config;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * marketintel.auth.*
 * keycloak = how we verify the Keycloak JWT forwarded by the gateway at login (token exchange).
 * token    = the tokens THIS backend issues and later validates.
 */
@ConfigurationProperties(prefix = "marketintel.auth")
public record AuthProperties(
        @DefaultValue Keycloak keycloak,
        @DefaultValue Token token,
        /** REQUIRED shared secret the gateway adds to /api/spend-insights/auth/* calls. */
        String gatewaySecret,
        @DefaultValue("X-Gateway-Secret") String gatewaySecretHeader,
        /** Prefix of the auth endpoints: {basePath}/token, {basePath}/refresh, {basePath}/logout. */
        @DefaultValue("/api/spend-insights/auth") String basePath) {

    public record Keycloak(
            String issuer,
            String jwkSetUri,
            /** Allowed "azp" (authorized party / client id) values. At least one is required. */
            List<String> allowedAzp,
            @DefaultValue("RS256") String jwsAlgorithm,
            /** Claim in the Keycloak token that identifies the user's account. */
            @DefaultValue("accountExternalReferenceCode") String accountClaim) {
    }

    public record Token(
            /** "iss" of tokens we issue. Must differ from the Keycloak issuer. */
            String issuer,
            /** "aud" of tokens we issue and require. */
            String audience,
            @DefaultValue("30m") Duration accessTtl,
            @DefaultValue("7d") Duration refreshTtl,
            /** PKCS#8 PEM text, or a location such as file:/etc/keys/token-private.pem */
            String privateKey,
            /** Dev only: generate a throw-away key when no private key is configured. */
            @DefaultValue("false") boolean allowEphemeralKey) {
    }
}
