package com.govcon.marketintel.shared.security;

import com.govcon.marketintel.auth.config.AuthProperties;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.util.matcher.IpAddressMatcher;
import org.springframework.util.StringUtils;

/**
 * Every request needs the gateway secret header (docs and the public JWKS excepted). Three filter chains, first match wins:
 *  1. POST {auth base}/token         -> must carry a valid KEYCLOAK token (login / token exchange)
 *  2. {auth base}/refresh, /logout   -> no bearer token; the refresh_token in the body is the credential
 *  (auth base = marketintel.auth.base-path, default /api/spend-insights/auth)
 * mode GATEWAY_ONLY (default): chains 1 and 3 do NOT validate any JWT (the gateway did); tokens are still issued.
 * mode TOKEN: chain 1 validates the Keycloak token, chain 3 validates our auth_token.
 *  3. everything else (business API) -> must carry a valid auth_token issued by THIS backend
 */
@Configuration
@EnableConfigurationProperties({SecurityProperties.class, AuthProperties.class})
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    private static final String[] DOC_PATHS = {"/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**"};
    private static final String JWKS_PATH = "/.well-known/jwks.json";

    /** Local development only: no token needed. */
    @Bean
    @ConditionalOnProperty(prefix = "marketintel.security", name = "enabled", havingValue = "false")
    SecurityFilterChain localChain(HttpSecurity http, SecurityProperties props) throws Exception {
        log.warn("Token validation is DISABLED (marketintel.security.enabled=false). Local development only!");
        baseline(http, props);
        http.authorizeHttpRequests(a -> a.anyRequest().permitAll());
        return http.build();
    }

    /** Chain 1: login / token exchange. */
    @Bean
    @Order(1)
    @ConditionalOnProperty(prefix = "marketintel.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    SecurityFilterChain tokenExchangeChain(HttpSecurity http, SecurityProperties props, AuthProperties auth,
                                           @Qualifier("keycloakJwtDecoder") ObjectProvider<JwtDecoder> keycloakDecoder) throws Exception {
        http.securityMatcher(auth.basePath() + "/token");
        baseline(http, props);
        gatewaySecret(http, auth, props);
        if (props.mode() == SecurityMode.TOKEN) {
            http.authorizeHttpRequests(a -> a.anyRequest().authenticated());
            resourceServer(http, keycloakDecoder.getObject());
        } else {
            http.authorizeHttpRequests(a -> a.anyRequest().permitAll()); // gateway already validated the user
        }
        return http.build();
    }

    /** Chain 2: refresh + logout. The opaque refresh token is checked against the database by the service. */
    @Bean
    @Order(2)
    @ConditionalOnProperty(prefix = "marketintel.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    SecurityFilterChain refreshChain(HttpSecurity http, SecurityProperties props, AuthProperties auth) throws Exception {
        http.securityMatcher(auth.basePath() + "/refresh", auth.basePath() + "/logout");
        baseline(http, props);
        gatewaySecret(http, auth, props);
        http.authorizeHttpRequests(a -> a.anyRequest().permitAll());
        return http.build();
    }

    /** Chain 3: business APIs, protected by our own auth_token. */
    @Bean
    @Order(3)
    @ConditionalOnProperty(prefix = "marketintel.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    SecurityFilterChain businessChain(HttpSecurity http, SecurityProperties props, AuthProperties auth,
                                      @Qualifier("accessTokenJwtDecoder") ObjectProvider<JwtDecoder> accessDecoder) throws Exception {
        baseline(http, props);
        gatewaySecret(http, auth, props);
        if (gatewayAddresses(props).isEmpty()) {
            log.info("No marketintel.security.allowed-gateway-ips set: relying on network rules to limit callers to the gateway");
        }
        http.authorizeHttpRequests(a -> {
            if (props.publicDocs()) {
                a.requestMatchers(DOC_PATHS).permitAll();
            }
            a.requestMatchers(JWKS_PATH).permitAll();
            if (props.mode() == SecurityMode.TOKEN) {
                a.anyRequest().authenticated();
            } else {
                a.anyRequest().permitAll(); // trusted: request came through the gateway (secret checked above)
            }
        });
        if (props.mode() == SecurityMode.TOKEN) {
            resourceServer(http, accessDecoder.getObject());
        }
        return http.build();
    }

    private void baseline(HttpSecurity http, SecurityProperties props) throws Exception {
        http.csrf(csrf -> csrf.disable()) // stateless API: no cookies, no session
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(b -> b.disable())
                .formLogin(f -> f.disable())
                .logout(l -> l.disable());
        List<IpAddressMatcher> addresses = gatewayAddresses(props);
        if (!addresses.isEmpty()) {
            http.addFilterBefore(new GatewayNetworkFilter(addresses), SecurityContextHolderFilter.class);
        }
    }

    /** Mandatory: every request must carry the gateway secret header (X-Gateway-Secret by default). */
    private void gatewaySecret(HttpSecurity http, AuthProperties auth, SecurityProperties props) {
        if (!StringUtils.hasText(auth.gatewaySecret())) {
            throw new IllegalStateException("marketintel.auth.gateway-secret (GATEWAY_SECRET) is not set. "
                    + "It is required to verify that requests come from the API gateway "
                    + "(or run locally with --spring.profiles.active=local).");
        }
        http.addFilterBefore(new GatewaySecretFilter(auth.gatewaySecretHeader(), auth.gatewaySecret(), req -> {
            String uri = req.getRequestURI();
            return uri.equals(JWKS_PATH) // public key: fetched by the gateway's decoder, no secret
                    || (props.publicDocs() && (uri.startsWith("/swagger-ui") || uri.startsWith("/v3/api-docs")));
        }), SecurityContextHolderFilter.class);
    }

    private void resourceServer(HttpSecurity http, JwtDecoder decoder) throws Exception {
        http.oauth2ResourceServer(o -> o
                .jwt(j -> j.decoder(decoder))
                .authenticationEntryPoint((req, res, ex) -> {
                    res.setHeader("WWW-Authenticate", "Bearer");
                    SecurityErrorWriter.write(req, res, 401, "UNAUTHORIZED", "Missing or invalid token");
                })
                .accessDeniedHandler((req, res, ex) ->
                        SecurityErrorWriter.write(req, res, 403, "FORBIDDEN", "Access denied")));
    }

    private static List<IpAddressMatcher> gatewayAddresses(SecurityProperties props) {
        List<IpAddressMatcher> result = new ArrayList<>();
        if (props.allowedGatewayIps() != null) {
            for (String ip : props.allowedGatewayIps()) {
                if (StringUtils.hasText(ip)) {
                    result.add(new IpAddressMatcher(ip.trim()));
                }
            }
        }
        return result;
    }
}
