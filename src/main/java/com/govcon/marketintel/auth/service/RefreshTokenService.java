package com.govcon.marketintel.auth.service;

import com.govcon.marketintel.auth.config.AuthProperties;
import com.govcon.marketintel.auth.model.RefreshToken;
import com.govcon.marketintel.auth.repository.RefreshTokenRepository;
import com.govcon.marketintel.shared.exception.InvalidTokenException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Opaque, hashed, rotating refresh tokens with replay detection. */
@Service
@ConditionalOnProperty(prefix = "marketintel.security", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    public record Issued(String token, String subject, String account) {
    }

    private final RefreshTokenRepository repository;
    private final Duration ttl;

    public RefreshTokenService(RefreshTokenRepository repository, AuthProperties props) {
        this.repository = repository;
        this.ttl = props.token().refreshTtl();
    }

    public long refreshTtlSeconds() {
        return ttl.toSeconds();
    }

    /** New login: starts a new token family. */
    @Transactional
    public Issued createForLogin(String subject, String account) {
        return create(subject, account, UUID.randomUUID().toString());
    }

    /**
     * Exchanges a valid refresh token for a new one (the old one is revoked).
     * A token that was already used or revoked means it leaked or is being replayed: the whole
     * family is revoked. noRollbackFor keeps that revocation even though we then answer 401.
     */
    @Transactional(noRollbackFor = InvalidTokenException.class)
    public Issued rotate(String rawToken) {
        RefreshToken current = repository.findForUpdate(hash(rawToken)).orElseThrow(InvalidTokenException::new);
        Instant now = Instant.now();
        if (current.getRevokedAt() != null) {
            repository.revokeFamily(current.getFamilyId(), now);
            log.warn("Refresh token reuse detected for subject {}: token family revoked", current.getSubject());
            throw new InvalidTokenException();
        }
        if (!current.getExpiresAt().isAfter(now)) {
            throw new InvalidTokenException();
        }
        current.revoke(now);
        return create(current.getSubject(), current.getAccount(), current.getFamilyId());
    }

    /** Logout: ends the whole session (family). Unknown tokens are ignored. */
    @Transactional
    public void revoke(String rawToken) {
        repository.findForUpdate(hash(rawToken))
                .ifPresent(t -> repository.revokeFamily(t.getFamilyId(), Instant.now()));
    }

    @Scheduled(cron = "0 15 * * * *")
    @Transactional
    public void purgeExpired() {
        int removed = repository.deleteExpired(Instant.now());
        if (removed > 0) {
            log.info("Removed {} expired refresh tokens", removed);
        }
    }

    private Issued create(String subject, String account, String familyId) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant now = Instant.now();
        repository.save(new RefreshToken(hash(raw), familyId, subject, account, now, now.plus(ttl)));
        return new Issued(raw, subject, account);
    }

    private static String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
