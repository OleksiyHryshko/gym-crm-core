package org.example.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private static final Logger log = LoggerFactory.getLogger(LoginAttemptService.class);
    private static final int MAX_ATTEMPTS = 3;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(5);

    private static class AttemptInfo {
        private int attempts;
        private Instant lockUntil;

        int incrementAttempts() {
            return ++attempts;
        }

        int getAttempts() {
            return attempts;
        }

        Instant getLockUntil() {
            return lockUntil;
        }

        void setLockUntil(Instant lockUntil) {
            this.lockUntil = lockUntil;
        }
    }

    private final ConcurrentHashMap<String, AttemptInfo> attemptsCache = new ConcurrentHashMap<>();

    @EventListener
    public void onAuthenticationFailure(AuthenticationFailureBadCredentialsEvent event) {
        if (event.getAuthentication() != null && event.getAuthentication().getPrincipal() != null) {
            loginFailed(event.getAuthentication().getName());
        }
    }

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        if (event.getAuthentication() != null) {
            loginSucceeded(event.getAuthentication().getName());
        }
    }

    public void loginFailed(String username) {
        if (username == null || username.isBlank()) {
            return;
        }
        attemptsCache.compute(username, (key, info) -> {
            if (info == null) {
                info = new AttemptInfo();
            }
            if (info.getLockUntil() != null && Instant.now().isAfter(info.getLockUntil())) {
                info = new AttemptInfo();
            }
            int currentAttempts = info.incrementAttempts();
            if (currentAttempts >= MAX_ATTEMPTS) {
                info.setLockUntil(Instant.now().plus(LOCK_DURATION));
                log.warn("User '{}' blocked for 5 minutes after {} failed login attempts", username, currentAttempts);
            } else {
                log.warn("Failed login attempt {}/{} for user '{}'", currentAttempts, MAX_ATTEMPTS, username);
            }
            return info;
        });
    }

    public void loginSucceeded(String username) {
        if (username != null && attemptsCache.remove(username) != null) {
            log.info("Cleared failed login attempt counter for user '{}'", username);
        }
    }

    public boolean isBlocked(String username) {
        if (username == null) {
            return false;
        }
        AttemptInfo info = attemptsCache.get(username);
        if (info == null || info.getLockUntil() == null) {
            return false;
        }
        if (Instant.now().isAfter(info.getLockUntil())) {
            attemptsCache.remove(username);
            log.info("Temporary login lock expired for user '{}'", username);
            return false;
        }
        return true;
    }
}