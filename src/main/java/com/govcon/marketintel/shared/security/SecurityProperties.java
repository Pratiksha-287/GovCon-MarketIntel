package com.govcon.marketintel.shared.security;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** General protection settings. Token-specific settings live in {@code AuthProperties} (marketintel.auth.*). */
@ConfigurationProperties(prefix = "marketintel.security")
public record SecurityProperties(
        @DefaultValue("true") boolean enabled,
        @DefaultValue("gateway-only") SecurityMode mode,
        /** Claim inside OUR access token that carries the account (token mode). */
        @DefaultValue("accountExternalReferenceCode") String accountClaim,
        List<String> allowedGatewayIps,
        @DefaultValue("true") boolean publicDocs) {
}
