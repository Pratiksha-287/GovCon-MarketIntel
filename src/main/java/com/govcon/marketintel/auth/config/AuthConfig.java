package com.govcon.marketintel.auth.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.util.StringUtils;

/**
 * Token plumbing. The encoder exists in every mode (we always issue tokens). The two decoders exist only in
 * mode "token" and are separate on purpose, so one kind of token can never be used for the other job:
 *  keycloakJwtDecoder    - checks the Keycloak token, only for POST /api/spend-insights/auth/token
 *  accessTokenJwtDecoder - checks OUR auth_token with OUR public key, for every business API
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(prefix = "marketintel.security", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AuthConfig {

    @Bean
    JwtEncoder jwtEncoder(TokenKeyProvider keys, AuthProperties props) {
        requireTokenSettings(props);
        return new NimbusJwtEncoder(new ImmutableJWKSet<SecurityContext>(new JWKSet(keys.rsaKey())));
    }

    /** Keycloak token: signature (Keycloak public keys, cached), issuer, expiry, and authorized party (azp). */
    @Bean
    @Qualifier("keycloakJwtDecoder")
    @ConditionalOnProperty(prefix = "marketintel.security", name = "mode", havingValue = "token")
    JwtDecoder keycloakJwtDecoder(AuthProperties props) {
        AuthProperties.Keycloak kc = props.keycloak();
        boolean hasJwks = StringUtils.hasText(kc.jwkSetUri());
        boolean hasIssuer = StringUtils.hasText(kc.issuer());
        if (!hasJwks && !hasIssuer) {
            throw new IllegalStateException("Set marketintel.auth.keycloak.issuer (KEYCLOAK_ISSUER) and/or "
                    + "marketintel.auth.keycloak.jwk-set-uri (KEYCLOAK_JWK_SET_URI), or run with the 'local' profile.");
        }
        List<String> azp = kc.allowedAzp() == null ? List.of()
                : kc.allowedAzp().stream().filter(StringUtils::hasText).map(String::trim).toList();
        if (azp.isEmpty()) {
            throw new IllegalStateException("Set marketintel.auth.keycloak.allowed-azp (KEYCLOAK_ALLOWED_AZP): "
                    + "the Keycloak client id(s) allowed to log in.");
        }
        if (hasIssuer && kc.issuer().equals(props.token().issuer())) {
            throw new IllegalStateException("marketintel.auth.token.issuer must differ from the Keycloak issuer");
        }
        SignatureAlgorithm algorithm = algorithm(kc.jwsAlgorithm());
        NimbusJwtDecoder decoder = (hasJwks
                ? NimbusJwtDecoder.withJwkSetUri(kc.jwkSetUri())
                : NimbusJwtDecoder.withIssuerLocation(kc.issuer()))
                .jwsAlgorithm(algorithm).build();

        List<OAuth2TokenValidator<Jwt>> validators = new ArrayList<>();
        validators.add(hasIssuer ? JwtValidators.createDefaultWithIssuer(kc.issuer()) : JwtValidators.createDefault());
        validators.add(new JwtClaimValidator<String>("azp", value -> value != null && azp.contains(value)));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(validators));
        return decoder;
    }

    /** Our auth_token: signature (our public key), issuer, expiry, audience, and token_use=access. */
    @Bean
    @Qualifier("accessTokenJwtDecoder")
    @ConditionalOnProperty(prefix = "marketintel.security", name = "mode", havingValue = "token")
    JwtDecoder accessTokenJwtDecoder(AuthProperties props, TokenKeyProvider keys) throws Exception {
        requireTokenSettings(props);
        AuthProperties.Token cfg = props.token();
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(keys.rsaKey().toRSAPublicKey())
                .signatureAlgorithm(SignatureAlgorithm.RS256).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(List.of(
                JwtValidators.createDefaultWithIssuer(cfg.issuer()),
                new JwtClaimValidator<List<String>>(JwtClaimNames.AUD, aud -> aud != null && aud.contains(cfg.audience())),
                new JwtClaimValidator<String>("token_use", "access"::equals))));
        return decoder;
    }

    private static void requireTokenSettings(AuthProperties props) {
        AuthProperties.Token cfg = props.token();
        if (!StringUtils.hasText(cfg.issuer()) || !StringUtils.hasText(cfg.audience())) {
            throw new IllegalStateException("Set marketintel.auth.token.issuer (AUTH_TOKEN_ISSUER) and "
                    + "marketintel.auth.token.audience (AUTH_TOKEN_AUDIENCE), or run with the 'local' profile.");
        }
    }

    private static SignatureAlgorithm algorithm(String name) {
        SignatureAlgorithm a = SignatureAlgorithm.from(name);
        if (a == null) {
            throw new IllegalStateException("Unsupported marketintel.auth.keycloak.jws-algorithm: " + name);
        }
        return a;
    }
}
