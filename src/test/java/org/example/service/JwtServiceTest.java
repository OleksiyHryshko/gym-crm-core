package org.example.service;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "bXlTdXBlclNlY3JldEtleUZvckd5bUNybUFwcGxpY2F0aW9uMjAyNg==";
    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 60_000L);
        userDetails = User.withUsername("John.Doe").password("encoded").authorities("ROLE_TRAINEE").build();
    }

    @Test
    void generateAndValidateToken_ValidUser_ReturnsTrue() {
        String token = jwtService.generateToken("John.Doe");

        assertNotNull(token);
        assertEquals("John.Doe", jwtService.extractUsername(token));
        assertTrue(jwtService.extractExpiration(token).getTime() > System.currentTimeMillis());
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void isTokenValid_DifferentUser_ReturnsFalse() {
        String token = jwtService.generateToken("Jane.Smith");
        assertFalse(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void extractUsername_ExpiredToken_ThrowsExpiredJwtException() {
        JwtService shortLived = new JwtService(SECRET, -1_000L);
        String expiredToken = shortLived.generateToken("John.Doe");

        assertThrows(ExpiredJwtException.class, () -> shortLived.extractUsername(expiredToken));
    }
}