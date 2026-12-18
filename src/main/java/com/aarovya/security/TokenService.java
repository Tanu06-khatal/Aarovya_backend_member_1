
package com.aarovya.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final SecureRandom secureRandom =
            new SecureRandom();

    private final long refreshExpiration;

    public TokenService(
            @Value("${app.jwt.refresh-expiration}")
            long refreshExpiration) {

        this.refreshExpiration = refreshExpiration;
    }

    public String generateRefreshToken() {

        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    public String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "Token hashing failed", e);
        }
    }

    public long getRefreshExpiration() {
        return refreshExpiration;
    }
}
