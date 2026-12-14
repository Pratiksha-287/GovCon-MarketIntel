package com.govcon.marketintel.shared.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.web.util.matcher.IpAddressMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Extra layer behind the real protection (firewall / private network): refuses connections whose
 * direct network address is not on the gateway allow-list. Uses the TCP peer address only and never
 * X-Forwarded-For, which a caller could fake.
 */
public class GatewayNetworkFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(GatewayNetworkFilter.class);

    private final List<IpAddressMatcher> allowed;

    public GatewayNetworkFilter(List<IpAddressMatcher> allowed) {
        this.allowed = allowed;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String remote = request.getRemoteAddr();
        if (!isAllowed(remote)) {
            log.warn("Rejected connection from non-gateway address {}", remote);
            SecurityErrorWriter.write(request, response, 403, "FORBIDDEN", "Requests are only accepted from the API gateway");
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean isAllowed(String remote) {
        try {
            return allowed.stream().anyMatch(m -> m.matches(remote));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
