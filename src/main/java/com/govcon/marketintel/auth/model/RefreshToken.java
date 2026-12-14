package com.govcon.marketintel.auth.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * A refresh token we issued. Only the SHA-256 hash is stored, never the token itself.
 * Every refresh rotates: the used token is revoked and a new one (same family) is issued.
 */
@Entity
@Table(name = "auth_refresh_tokens", indexes = {
        @Index(name = "idx_auth_refresh_family", columnList = "family_id"),
        @Index(name = "idx_auth_refresh_expires", columnList = "expires_at")})
@Getter
@NoArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    /** All tokens descending from one login share a family, so a replay can revoke the whole chain. */
    @Column(name = "family_id", nullable = false, length = 36)
    private String familyId;

    @Column(name = "subject", nullable = false)
    private String subject;

    @Column(name = "account_external_reference_code", length = 100) // empty in gateway-only mode
    private String account;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    public RefreshToken(String tokenHash, String familyId, String subject, String account,
                        Instant issuedAt, Instant expiresAt) {
        this.tokenHash = tokenHash;
        this.familyId = familyId;
        this.subject = subject;
        this.account = account;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
    }

    public void revoke(Instant when) {
        this.revokedAt = when;
    }
}
