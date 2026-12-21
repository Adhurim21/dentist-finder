package com.dentalfinder.dentist_finder.security;

import com.dentalfinder.dentist_finder.exception.TooManyAttemptsException;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Locks logins after repeated failures. Attempts are counted per email and per client address,
 * so someone on another connection cannot lock a real user out. The counts live in memory
 * and start again when the app restarts.
 */
@Service
public class LoginAttemptService {

    private final Map<String, Integer> attempts = new ConcurrentHashMap<>();
    private final Map<String, Instant> lockoutUntil = new ConcurrentHashMap<>();

    private static final int MAX_ATTEMPTS = 7;
    private static final Duration LOCKOUT_TIME = Duration.ofMinutes(15);

    public void checkNotLocked(String email) {
        String key = key(email);
        Instant lockedUntil = lockoutUntil.get(key);
        if (lockedUntil == null) {
            return;
        }
        Instant now = Instant.now();
        if (now.isBefore(lockedUntil)) {
            throw new TooManyAttemptsException(Duration.between(now, lockedUntil).toSeconds() + 1);
        }
        lockoutUntil.remove(key);       // the lockout is over
    }

    public void recordFailure(String email) {
        String key = key(email);
        int count = attempts.merge(key, 1, Integer::sum);
        if (count >= MAX_ATTEMPTS) {
            lockoutUntil.put(key, Instant.now().plus(LOCKOUT_TIME));
            attempts.remove(key);
        }
    }

    public void recordSuccess(String email) {
        String key = key(email);
        attempts.remove(key);
        lockoutUntil.remove(key);
    }

    private String key(String email) {
        String normalized = email == null ? "" : email.trim().toLowerCase();
        return normalized + "|" + clientAddress();
    }

    // Behind a proxy, set server.forward-headers-strategy=framework so this is the real client
    private String clientAddress() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes request) {
            return request.getRequest().getRemoteAddr();
        }
        return "unknown";
    }
}
