package com.govcon.marketintel.auth.service;

import com.govcon.marketintel.auth.dto.TokenResponse;
import com.govcon.marketintel.shared.exception.AccountMissingException;
import com.govcon.marketintel.shared.exception.InvalidTokenException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import com.nimbusds.jwt.JWTParser;
import java.text.ParseException;
import org.springframework.util.StringUtils;

/** Step 3 of the flow: Keycloak identity in, our own access + refresh token out. */
@Service
@ConditionalOnProperty(prefix = "marketintel.security", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AccountResolver accountResolver;
    private final AccessTokenService accessTokens;
    private final RefreshTokenService refreshTokens;

    public AuthService(AccountResolver accountResolver, AccessTokenService accessTokens, RefreshTokenService refreshTokens) {
        this.accountResolver = accountResolver;
        this.accessTokens = accessTokens;
        this.refreshTokens = refreshTokens;
    }

    /** @param keycloakToken already verified (signature, issuer, expiry, azp) by the security filter chain */
    public TokenResponse exchange(Jwt keycloakToken) {
        String subject = keycloakToken.getSubject();
        if (!StringUtils.hasText(subject)) {
            throw new InvalidTokenException();
        }
        String account = accountResolver.resolve(keycloakToken).orElseThrow(AccountMissingException::new);
        RefreshTokenService.Issued refresh = refreshTokens.createForLogin(subject, account);
        log.info("Issued tokens for subject {} (account {})", subject, account);
        return response(accessTokens.issue(subject, account), refresh.token());
    }

    /**
     * Gateway-only mode: the gateway already validated the Keycloak JWT, so it is NOT verified again here.
     * We only read "sub" (unverified, for traceability) and issue tokens without an account.
     */
    public TokenResponse exchangeTrustingGateway(String authorizationHeader) {
        String subject = unverifiedSubject(authorizationHeader);
        RefreshTokenService.Issued refresh = refreshTokens.createForLogin(subject, null);
        log.info("Issued tokens (gateway-only mode) for subject {}", subject);
        return response(accessTokens.issue(subject, null), refresh.token());
    }

    private static String unverifiedSubject(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.regionMatches(true, 0, "Bearer ", 0, 7)) {
            try {
                String sub = JWTParser.parse(authorizationHeader.substring(7).trim()).getJWTClaimsSet().getSubject();
                if (StringUtils.hasText(sub)) {
                    return sub;
                }
            } catch (ParseException ignored) {
                // not a readable JWT: fall through
            }
        }
        return "gateway-user";
    }

    public TokenResponse refresh(String refreshToken) {
        RefreshTokenService.Issued next = refreshTokens.rotate(refreshToken);
        return response(accessTokens.issue(next.subject(), next.account()), next.token());
    }

    public void logout(String refreshToken) {
        refreshTokens.revoke(refreshToken);
    }

    private TokenResponse response(String access, String refresh) {
        return new TokenResponse(access, refresh, "Bearer", accessTokens.accessTtlSeconds(), refreshTokens.refreshTtlSeconds());
    }
}
