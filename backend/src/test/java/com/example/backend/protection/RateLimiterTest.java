package com.example.backend.protection;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimiterTest
{
    // A clock that the test moves by hand, so it doesn't have to wait
    private Instant now = Instant.parse("2026-12-01T10:00:00Z");
    private final RateLimiter limiter = new RateLimiter(2, Duration.ofMinutes(1), () -> now);

    @Test
    void stopsAfterTheLimitAndStartsOverLater()
    {
        assertTrue(limiter.allow("ann"));
        assertTrue(limiter.allow("ann"));
        assertFalse(limiter.allow("ann"));

        now = now.plusSeconds(60);
        assertTrue(limiter.allow("ann"));
    }

    @Test
    void visitorsDoNotShareALimit()
    {
        limiter.allow("ann");
        limiter.allow("ann");

        assertTrue(limiter.allow("bob"));
    }

    @Test
    void manyNewNamesShareOneCount()
    {
        for (int i = 0; i < 50_000; i++) limiter.allow("visitor " + i);

        assertTrue(limiter.allow("new 1"));
        assertTrue(limiter.allow("new 2"));
        assertFalse(limiter.allow("new 3"));
    }

    @Test
    void oneHomeWithIpv6IsOneVisitor()
    {
        String first = RateLimitFilter.shortenAddress("2001:db8:1:2::1");

        assertEquals(first, RateLimitFilter.shortenAddress("2001:db8:1:2:aaaa:bbbb:cccc:dddd"));
        assertNotEquals(first, RateLimitFilter.shortenAddress("2001:db8:1:3::1"));
        assertEquals("203.0.113.7", RateLimitFilter.shortenAddress("203.0.113.7"));
    }
}
