package com.govcon.marketintel.shared.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.function.Predicate;
import org.springframework.web.filter.OncePerRequestFilter;

/** Required: the gateway adds a shared secret header to its requests; anything else is refused with 403. */
public class GatewaySecretFilter extends OncePerRequestFilter {

    private final String header;
    private final byte[] secret;
    private final Predicate<HttpServletRequest> exempt;

    public GatewaySecretFilter(String header, String secret, Predicate<HttpServletRequest> exempt) {
        this.header = header;
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.exempt = exempt;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return exempt.test(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String supplied = request.getHeader(header);
        if (supplied == null || !MessageDigest.isEqual(supplied.getBytes(StandardCharsets.UTF_8), secret)) {
            SecurityErrorWriter.write(request, response, 403, "FORBIDDEN", "Requests are only accepted from the API gateway");
            return;
        }
        chain.doFilter(request, response);
    }
}
