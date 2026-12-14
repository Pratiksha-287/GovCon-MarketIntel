package com.govcon.marketintel.auth.service;

import java.util.Optional;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Decides which account a freshly authenticated Keycloak user belongs to.
 * Default implementation reads a claim; replace it (e.g. database lookup by Keycloak "sub")
 * without touching anything else.
 */
public interface AccountResolver {
    Optional<String> resolve(Jwt keycloakToken);
}
