package com.epam.training.trainerworkloadservice.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "bXlTdXBlclNlY3JldEtleUZvckd5bUNybUFwcGxpY2F0aW9uMjAyNg==";
    private JwtService jwtService;
    private SecretKey key;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET);
        key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));
    }

    @Test
    void validToken_ExtractsUsernameAndValidatesTrue() {
        String token = buildToken("John.Doe", System.currentTimeMillis() + 60_000);

        assertTrue(jwtService.isTokenValid(token));
        assertEquals("John.Doe", jwtService.extractUsername(token));
        assertTrue(jwtService.extractExpiration(token).after(new Date()));
    }

    @Test
    void expiredToken_ReturnsFalse() {
        String expired = buildToken("John.Doe", System.currentTimeMillis() - 1_000);
        assertFalse(jwtService.isTokenValid(expired));
    }

    @Test
    void malformedToken_ReturnsFalse() {
        assertFalse(jwtService.isTokenValid("not.a.jwt"));
    }

    private String buildToken(String subject, long expiresAtMs) {
        return Jwts.builder()
                .subject(subject)
                .issuedAt(new Date())
                .expiration(new Date(expiresAtMs))
                .signWith(key)
                .compact();
    }
}