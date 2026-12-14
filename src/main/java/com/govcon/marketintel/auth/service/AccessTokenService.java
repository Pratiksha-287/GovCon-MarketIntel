package com.govcon.marketintel.auth.service;

import com.govcon.marketintel.auth.config.AuthProperties;
import com.govcon.marketintel.auth.config.TokenKeyProvider;
import com.govcon.marketintel.shared.security.SecurityProperties;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Signs our own short-lived access token (the "auth_token"). */
@Service
@ConditionalOnProperty(prefix = "marketintel.security", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AccessTokenService {

    /** Marks the token as an access token; checked again when the token is validated. */
    public static final String TOKEN_USE_CLAIM = "token_use";
    public static final String TOKEN_USE_ACCESS = "access";

    private final JwtEncoder encoder;
    private final TokenKeyProvider keys;
    private final AuthProperties.Token cfg;
    private final String accountClaim;

    public AccessTokenService(JwtEncoder encoder, TokenKeyProvider keys, AuthProperties props, SecurityProperties security) {
        this.encoder = encoder;
        this.keys = keys;
        this.cfg = props.token();
        this.accountClaim = security.accountClaim();
    }

    public String issue(String subject, String account) {
        Instant now = Instant.now();
        JwtClaimsSet.Builder builder = JwtClaimsSet.builder()
                .issuer(cfg.issuer())
                .subject(subject)
                .audience(List.of(cfg.audience()))
                .issuedAt(now)
                .expiresAt(now.plus(cfg.accessTtl()))
                .id(UUID.randomUUID().toString())
                .claim(TOKEN_USE_CLAIM, TOKEN_USE_ACCESS);
        if (account != null) { // gateway-only mode: tokens carry no account
            builder.claim(accountClaim, account);
        }
        JwtClaimsSet claims = builder.build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).keyId(keys.rsaKey().getKeyID()).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long accessTtlSeconds() {
        return cfg.accessTtl().toSeconds();
    }
}
