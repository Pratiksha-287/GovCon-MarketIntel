package com.govcon.marketintel.auth.config;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Holds the RSA key pair used to sign (private) and verify (public) the tokens we issue.
 * Only the private key is configured; the public key is derived from it and published as JWKS
 * so the gateway can validate our auth_token.
 */
@Component
@ConditionalOnProperty(prefix = "marketintel.security", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TokenKeyProvider {

    private static final Logger log = LoggerFactory.getLogger(TokenKeyProvider.class);

    private final RSAKey key;

    public TokenKeyProvider(AuthProperties props, ResourceLoader resourceLoader) {
        this.key = load(props.token(), resourceLoader);
    }

    /** Public + private key (private part used only for signing). */
    public RSAKey rsaKey() {
        return key;
    }

    /** Public JWKS document for the gateway. */
    public Map<String, Object> publicJwks() {
        return new JWKSet(key.toPublicJWK()).toJSONObject();
    }

    private static RSAKey load(AuthProperties.Token cfg, ResourceLoader loader) {
        try {
            if (!StringUtils.hasText(cfg.privateKey())) {
                if (!cfg.allowEphemeralKey()) {
                    throw new IllegalStateException("marketintel.auth.token.private-key (AUTH_PRIVATE_KEY) is not set. "
                            + "Generate one with: openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out token-private.pem "
                            + "(local dev only: set AUTH_ALLOW_EPHEMERAL_KEY=true).");
                }
                log.warn("Using a THROW-AWAY signing key: tokens stop working on restart and differ per instance. Dev only!");
                KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
                gen.initialize(2048);
                KeyPair pair = gen.generateKeyPair();
                return build((RSAPublicKey) pair.getPublic(), pair.getPrivate());
            }
            String text = cfg.privateKey().trim();
            String pem = text.startsWith("-----BEGIN")
                    ? text
                    : loader.getResource(text).getContentAsString(StandardCharsets.UTF_8);
            if (pem.contains("BEGIN RSA PRIVATE KEY")) {
                throw new IllegalStateException("The private key is in PKCS#1 format. Convert: "
                        + "openssl pkcs8 -topk8 -nocrypt -in old.pem -out token-private.pem");
            }
            String base64 = pem.replace("\\n", "")
                    .replaceAll("-----BEGIN [A-Z ]+-----", "")
                    .replaceAll("-----END [A-Z ]+-----", "")
                    .replaceAll("\\s", "");
            PrivateKey priv = KeyFactory.getInstance("RSA")
                    .generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(base64)));
            if (!(priv instanceof RSAPrivateCrtKey crt)) {
                throw new IllegalStateException("The private key must be an RSA key");
            }
            if (crt.getModulus().bitLength() < 2048) {
                throw new IllegalStateException("The RSA key must be at least 2048 bits");
            }
            RSAPublicKey pub = (RSAPublicKey) KeyFactory.getInstance("RSA")
                    .generatePublic(new RSAPublicKeySpec(crt.getModulus(), crt.getPublicExponent()));
            return build(pub, priv);
        } catch (GeneralSecurityException | IOException | JOSEException | IllegalArgumentException e) {
            throw new IllegalStateException("Cannot load the token signing key: " + e.getMessage(), e);
        }
    }

    private static RSAKey build(RSAPublicKey pub, PrivateKey priv) throws JOSEException {
        return new RSAKey.Builder(pub)
                .privateKey(priv)
                .keyUse(KeyUse.SIGNATURE)
                .algorithm(JWSAlgorithm.RS256)
                .keyIDFromThumbprint()
                .build();
    }
}
