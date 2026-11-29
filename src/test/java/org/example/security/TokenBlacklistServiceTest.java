package org.example.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class TokenBlacklistServiceTest {

    private TokenBlacklistService tokenBlacklistService;

    @BeforeEach
    void setUp() {
        tokenBlacklistService = new TokenBlacklistService();
    }

    @Test
    void blacklist_ValidFutureToken_IsBlacklisted() {
        Date future = new Date(System.currentTimeMillis() + 60_000);
        tokenBlacklistService.blacklist("jwt-1", future);

        assertTrue(tokenBlacklistService.isBlacklisted("jwt-1"));
        assertFalse(tokenBlacklistService.isBlacklisted("other-jwt"));
        assertFalse(tokenBlacklistService.isBlacklisted(null));
    }

    @Test
    void isBlacklisted_ExpiredToken_ReturnsFalseAndEvicts() {
        Date past = new Date(System.currentTimeMillis() - 1_000);
        tokenBlacklistService.blacklist("expired-jwt", past);

        assertFalse(tokenBlacklistService.isBlacklisted("expired-jwt"));
    }
}