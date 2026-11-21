package com.moodboard.app.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Bloqueio temporário por e-mail após falhas seguidas de login (em memória). */
@Service
public class LoginAttemptService {

    static final int MAX_FAILURES = 5;
    static final Duration LOCK_TIME = Duration.ofMinutes(5);

    private static final class Entry {
        int failures;
        Instant lockedUntil;
    }

    private final Map<String, Entry> attempts = new ConcurrentHashMap<>();

    public boolean isLocked(String key) {
        Entry e = attempts.get(key);
        if (e == null || e.lockedUntil == null) return false;
        if (Instant.now().isAfter(e.lockedUntil)) {
            attempts.remove(key);
            return false;
        }
        return true;
    }

    public void recordFailure(String key) {
        attempts.compute(key, (k, e) -> {
            if (e == null) e = new Entry();
            e.failures++;
            if (e.failures >= MAX_FAILURES) {
                e.lockedUntil = Instant.now().plus(LOCK_TIME);
            }
            return e;
        });
    }

    public void recordSuccess(String key) {
        attempts.remove(key);
    }
}
