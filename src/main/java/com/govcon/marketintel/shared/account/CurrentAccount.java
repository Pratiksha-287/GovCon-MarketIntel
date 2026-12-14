package com.govcon.marketintel.shared.account;

import com.govcon.marketintel.shared.exception.AccountMissingException;
import com.govcon.marketintel.shared.security.SecurityMode;
import com.govcon.marketintel.shared.security.SecurityProperties;
import java.util.Collection;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Single place that decides which account's rows are returned.
 *
 * Security ON (default): the account is read from the VERIFIED token (claim marketintel.security.account-claim).
 * A valid token without an account never falls back to "all rows" - it gets 403.
 *
 * Mode GATEWAY_ONLY (current) or security OFF (profile "local" only): behaves as before - marketintel.account / ACCOUNT_CODE,
 * empty meaning no restriction.
 */
@Component
public class CurrentAccount {

    private final SecurityProperties security;
    private final String fixedAccount;

    public CurrentAccount(SecurityProperties security, @Value("${marketintel.account:}") String fixedAccount) {
        this.security = security;
        this.fixedAccount = fixedAccount;
    }

    public Optional<String> get() {
        if (!security.enabled() || security.mode() == SecurityMode.GATEWAY_ONLY) {
            return fixedAccount == null || fixedAccount.isBlank() ? Optional.empty() : Optional.of(fixedAccount.trim());
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwt) {
            Object claim = jwt.getToken().getClaim(security.accountClaim());
            if (claim instanceof String text && !text.isBlank()) {
                return Optional.of(text.trim());
            }
            if (claim instanceof Collection<?> list && list.size() == 1
                    && list.iterator().next() instanceof String single && !single.isBlank()) {
                return Optional.of(single.trim());
            }
        }
        throw new AccountMissingException();
    }
}
