package org.example.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;

import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTest {

    private LoginAttemptService loginAttemptService;

    @BeforeEach
    void setUp() {
        loginAttemptService = new LoginAttemptService();
    }

    @Test
    void isBlocked_Initially_ReturnsFalse() {
        assertFalse(loginAttemptService.isBlocked("John.Doe"));
        assertFalse(loginAttemptService.isBlocked(null));
    }

    @Test
    void loginFailed_BlocksAfterThreeAttempts() {
        loginAttemptService.loginFailed("John.Doe");
        assertFalse(loginAttemptService.isBlocked("John.Doe"));

        loginAttemptService.loginFailed("John.Doe");
        assertFalse(loginAttemptService.isBlocked("John.Doe"));

        loginAttemptService.loginFailed("John.Doe");
        assertTrue(loginAttemptService.isBlocked("John.Doe"));
    }

    @Test
    void loginSucceeded_ClearsAttempts() {
        loginAttemptService.loginFailed("John.Doe");
        loginAttemptService.loginFailed("John.Doe");
        loginAttemptService.loginSucceeded("John.Doe");

        loginAttemptService.loginFailed("John.Doe");
        assertFalse(loginAttemptService.isBlocked("John.Doe"));
    }

    @Test
    void eventListeners_TrackFailuresAndResetOnSuccess() {
        var auth = new UsernamePasswordAuthenticationToken("Jane.Smith", "bad");
        var failureEvent = new AuthenticationFailureBadCredentialsEvent(auth, new BadCredentialsException("bad"));

        loginAttemptService.onAuthenticationFailure(failureEvent);
        loginAttemptService.onAuthenticationFailure(failureEvent);
        loginAttemptService.onAuthenticationFailure(failureEvent);
        assertTrue(loginAttemptService.isBlocked("Jane.Smith"));

        loginAttemptService.onAuthenticationSuccess(new AuthenticationSuccessEvent(auth));
        assertFalse(loginAttemptService.isBlocked("Jane.Smith"));
    }
}