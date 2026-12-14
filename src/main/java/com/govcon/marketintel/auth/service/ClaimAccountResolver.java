package com.govcon.marketintel.auth.service;

import com.govcon.marketintel.auth.config.AuthProperties;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Reads the account from a claim of the verified Keycloak token. Accepted shapes:
 * text, a number (e.g. a Liferay account id), or a list with exactly one such value.
 * A claim name with dots (a.b.c) is also looked up as a nested object, because Keycloak
 * nests such claims. Several accounts (list with more than one value) are NOT guessed: no account.
 */
@Component
@ConditionalOnProperty(prefix = "marketintel.security", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ClaimAccountResolver implements AccountResolver {

    private final String claimName;

    public ClaimAccountResolver(AuthProperties props) {
        this.claimName = props.keycloak().accountClaim();
    }

    @Override
    public Optional<String> resolve(Jwt token) {
        Object claim = token.getClaim(claimName);
        if (claim == null && claimName.contains(".")) {
            claim = nested(token.getClaims(), claimName.split("\\."));
        }
        return asAccount(claim);
    }

    private static Object nested(Map<String, Object> root, String[] path) {
        Object current = root;
        for (String part : path) {
            if (!(current instanceof Map<?, ?> map)) {
                return null;
            }
            current = map.get(part);
        }
        return current;
    }

    private static Optional<String> asAccount(Object claim) {
        if (claim instanceof Collection<?> list) {
            return list.size() == 1 ? asAccount(list.iterator().next()) : Optional.empty();
        }
        if (claim instanceof String text && !text.isBlank()) {
            return Optional.of(text.trim());
        }
        if (claim instanceof Number number) {
            return Optional.of(number.toString());
        }
        return Optional.empty();
    }
}
