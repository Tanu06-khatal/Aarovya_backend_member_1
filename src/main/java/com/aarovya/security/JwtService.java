
package com.aarovya.security;

import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long accessExpiration;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-expiration}")
            long accessExpiration) {

        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret));

        this.accessExpiration = accessExpiration;
    }

    public String generateAccessToken(
            Long userId, Long sessionId) {

        Instant now = Instant.now();

        return Jwts.builder()
                .issuer("aarovya")
                .subject(userId.toString())
                .claim("sessionId", sessionId)
                .claim("tokenType", "ACCESS")
                .issuedAt(Date.from(now))
                .expiration(Date.from(
                        now.plusMillis(accessExpiration)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public Claims parseAccessToken(String token) {

        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer("aarovya")
                .require("tokenType", "ACCESS")
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (claims.getExpiration() == null
                || claims.getSubject() == null
                || claims.get("sessionId") == null) {

            throw new IllegalArgumentException(
                    "Invalid token claims");
        }

        return claims;
    }

    public Long extractUserId(Claims claims) {
        return Long.valueOf(claims.getSubject());
    }

    public Long extractSessionId(Claims claims) {

        Number sessionId =
                claims.get("sessionId", Number.class);

        return sessionId.longValue();
    }

    public long getAccessExpiration() {
        return accessExpiration;
    }
}
