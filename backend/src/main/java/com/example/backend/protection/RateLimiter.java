package com.example.backend.protection;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.HashMap;
import java.util.Map;

// Counts how often each visitor does something, and says when it is too often.
// The counts start over when the window ends
public class RateLimiter
{
    // More names than this share one count, so an attacker with many addresses can't fill the memory
    private static final int MAX_NAMES = 50_000;
    private static final String EVERYONE_ELSE = "everyone else";

    private final int limit;
    private final Duration window;
    private final InstantSource clock;
    private final Map<String, Count> counts = new HashMap<>();

    private static class Count
    {
        private int used;
        private Instant end;
    }

    public RateLimiter(int limit, Duration window, InstantSource clock)
    {
        this.limit = limit;
        this.window = window;
        this.clock = clock;
    }

    public synchronized boolean allow(String name)
    {
        Instant now = clock.instant();
        if (!counts.containsKey(name) && counts.size() >= MAX_NAMES)
        {
            counts.values().removeIf(count -> !now.isBefore(count.end));
            if (counts.size() >= MAX_NAMES) name = EVERYONE_ELSE;
        }

        Count count = counts.computeIfAbsent(name, newName -> new Count());
        if (count.end == null || !now.isBefore(count.end))
        {
            count.used = 0;
            count.end = now.plus(window);
        }
        if (count.used >= limit) return false;
        count.used++;
        return true;
    }

    public Duration getWindow() { return window; }
}
