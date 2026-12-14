package com.govcon.marketintel.auth.api;

import com.govcon.marketintel.auth.dto.RefreshRequest;
import com.govcon.marketintel.auth.dto.TokenResponse;
import com.govcon.marketintel.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${marketintel.auth.base-path:/api/spend-insights/auth}")
@Tag(name = "Authentication")
@ConditionalOnProperty(prefix = "marketintel.security", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @Operation(summary = "Exchange the Keycloak token for backend tokens",
            description = "Send the Keycloak JWT as Bearer token. Returns a 30-minute auth_token and a refresh_token. "
                    + "Token mode: the Keycloak JWT is validated here and the user needs an account (else 403). "
                    + "Gateway-only mode: the gateway secret header is the proof; no account is needed.")
    @PostMapping("/token")
    public ResponseEntity<TokenResponse> exchange(@AuthenticationPrincipal Jwt keycloakToken,
                                                  @RequestHeader(value = "Authorization", required = false) String authorization) {
        // token mode: the security chain already verified the Keycloak JWT (keycloakToken != null)
        // gateway-only mode: the gateway verified it; we trust the gateway secret
        return noStore(keycloakToken != null
                ? service.exchange(keycloakToken)
                : service.exchangeTrustingGateway(authorization));
    }

    @Operation(summary = "Renew tokens",
            description = "No Bearer token needed: the refresh_token authenticates the call. It is single-use; "
                    + "the response contains a new auth_token AND a new refresh_token that replaces it.")
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return noStore(service.refresh(request.refreshToken()));
    }

    @Operation(summary = "Logout", description = "Revokes the session behind this refresh_token. Always 204.")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        service.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    /** Flat JSON body ({auth_token, refresh_token, expires_in, ...}) as agreed with the gateway/React team. */
    private static ResponseEntity<TokenResponse> noStore(TokenResponse tokens) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(tokens);
    }
}
