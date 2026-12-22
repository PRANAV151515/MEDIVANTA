package com.medivanta.backend.security;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimiter {

    private static final int PURGE_THRESHOLD = 10_000;
    // Must be longer than the longest window used anywhere (currently 1 hour)
    private static final long KEEP_MS = Duration.ofHours(2).toMillis();

    private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    /** Records one hit. Returns false if the limit for this window is already used up. */
    public boolean tryAcquire(String key, int limit, Duration window) {
        purgeIfLarge();
        Deque<Long> deque = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (deque) {
            long now = System.currentTimeMillis();
            trim(deque, now, window);
            if (deque.size() >= limit) {
                return false;
            }
            deque.addLast(now);
            return true;
        }
    }

    /** True if the key already has `limit` or more hits in the window. Does not record. */
    public boolean isLimited(String key, int limit, Duration window) {
        Deque<Long> deque = hits.get(key);
        if (deque == null) {
            return false;
        }
        synchronized (deque) {
            trim(deque, System.currentTimeMillis(), window);
            return deque.size() >= limit;
        }
    }

    /** Records one hit without checking the limit. */
    public void record(String key) {
        purgeIfLarge();
        Deque<Long> deque = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (deque) {
            deque.addLast(System.currentTimeMillis());
        }
    }

    public void clear(String key) {
        hits.remove(key);
    }

    private void trim(Deque<Long> deque, long now, Duration window) {
        long windowMs = window.toMillis();
        while (!deque.isEmpty() && now - deque.peekFirst() >= windowMs) {
            deque.pollFirst();
        }
    }

    private void purgeIfLarge() {
        if (hits.size() < PURGE_THRESHOLD) {
            return;
        }
        long now = System.currentTimeMillis();
        hits.entrySet().removeIf(entry -> {
            Deque<Long> deque = entry.getValue();
            synchronized (deque) {
                return deque.isEmpty() || now - deque.peekLast() > KEEP_MS;
            }
        });
    }
}
