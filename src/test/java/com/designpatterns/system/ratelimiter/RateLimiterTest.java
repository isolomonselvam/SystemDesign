package com.designpatterns.system.ratelimiter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.Instant;

/**
 * Unit tests for both rate limiter algorithms.
 * Time is advanced by hand, so these tests never sleep.
 */
class RateLimiterTest {

    private MutableClock clock;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    @DisplayName("Token bucket should allow a burst up to capacity")
    void testTokenBucketBurst() {
        RateLimiter limiter = new TokenBucketRateLimiter(3, Duration.ofSeconds(1), clock);

        assertTrue(limiter.tryAcquire());
        assertTrue(limiter.tryAcquire());
        assertTrue(limiter.tryAcquire());
        assertFalse(limiter.tryAcquire(), "The bucket is empty");

        assertEquals(1, limiter.getRejectedCount());
        assertEquals(0, limiter.getAvailablePermits());
    }

    @Test
    @DisplayName("Token bucket should refill one token per interval")
    void testTokenBucketRefill() {
        RateLimiter limiter = new TokenBucketRateLimiter(2, Duration.ofSeconds(1), clock);
        limiter.tryAcquire();
        limiter.tryAcquire();
        assertFalse(limiter.tryAcquire());

        clock.advance(Duration.ofSeconds(1));
        assertEquals(1, limiter.getAvailablePermits());
        assertTrue(limiter.tryAcquire());
        assertFalse(limiter.tryAcquire());
    }

    @Test
    @DisplayName("Token bucket should keep fractional tokens across partial intervals")
    void testFractionalRefill() {
        RateLimiter limiter = new TokenBucketRateLimiter(1, Duration.ofSeconds(1), clock);
        assertTrue(limiter.tryAcquire());
        assertFalse(limiter.tryAcquire());

        clock.advance(Duration.ofMillis(500));
        assertEquals(0, limiter.getAvailablePermits(), "Half an interval is not a whole token");

        clock.advance(Duration.ofMillis(500));
        assertEquals(1, limiter.getAvailablePermits());
        assertTrue(limiter.tryAcquire());
    }

    @Test
    @DisplayName("Token bucket should never refill beyond capacity")
    void testBucketCap() {
        RateLimiter limiter = new TokenBucketRateLimiter(2, Duration.ofMillis(100), clock);

        clock.advance(Duration.ofMinutes(10));

        assertEquals(2, limiter.getAvailablePermits());
        assertTrue(limiter.tryAcquire());
        assertTrue(limiter.tryAcquire());
        assertFalse(limiter.tryAcquire());
    }

    @Test
    @DisplayName("Token bucket should reject invalid configuration")
    void testTokenBucketValidation() {
        assertThrows(IllegalArgumentException.class,
                () -> new TokenBucketRateLimiter(0, Duration.ofSeconds(1), clock));
        assertThrows(IllegalArgumentException.class,
                () -> new TokenBucketRateLimiter(1, Duration.ZERO, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new TokenBucketRateLimiter(1, null, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new TokenBucketRateLimiter(1, Duration.ofSeconds(1), null));
    }

    @Test
    @DisplayName("Fixed window should allow the configured number of requests")
    void testFixedWindowAllowance() {
        RateLimiter limiter = new FixedWindowRateLimiter(4, Duration.ofSeconds(1), clock);

        for (int i = 0; i < 4; i++) {
            assertTrue(limiter.tryAcquire(), "Request " + (i + 1) + " should be allowed");
        }
        assertFalse(limiter.tryAcquire());
        assertEquals(1, limiter.getRejectedCount());
        assertEquals(0, limiter.getAvailablePermits());
    }

    @Test
    @DisplayName("Fixed window should reset when the window ends")
    void testFixedWindowReset() {
        RateLimiter limiter = new FixedWindowRateLimiter(2, Duration.ofSeconds(1), clock);
        limiter.tryAcquire();
        limiter.tryAcquire();
        assertFalse(limiter.tryAcquire());

        clock.advance(Duration.ofMillis(999));
        assertFalse(limiter.tryAcquire(), "Still inside the first window");

        clock.advance(Duration.ofMillis(1));
        assertEquals(2, limiter.getAvailablePermits(), "A new window starts at the boundary");
        assertTrue(limiter.tryAcquire());
    }

    @Test
    @DisplayName("Fixed window should start a new window when time jumps several windows ahead")
    void testFixedWindowLongJump() {
        RateLimiter limiter = new FixedWindowRateLimiter(1, Duration.ofSeconds(1), clock);
        assertTrue(limiter.tryAcquire());
        assertFalse(limiter.tryAcquire());

        clock.advance(Duration.ofMinutes(5));

        assertEquals(1, limiter.getAvailablePermits());
        assertTrue(limiter.tryAcquire());
    }

    @Test
    @DisplayName("Fixed window should reject invalid configuration")
    void testFixedWindowValidation() {
        assertThrows(IllegalArgumentException.class,
                () -> new FixedWindowRateLimiter(0, Duration.ofSeconds(1), clock));
        assertThrows(IllegalArgumentException.class,
                () -> new FixedWindowRateLimiter(1, Duration.ZERO, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new FixedWindowRateLimiter(1, null, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new FixedWindowRateLimiter(1, Duration.ofSeconds(1), null));
    }

    @Test
    @DisplayName("Token bucket should admit exactly capacity requests for a burst, then throttle")
    void testSustainedTraffic() {
        RateLimiter limiter = new TokenBucketRateLimiter(5, Duration.ofMillis(100), clock);

        int allowed = 0;
        for (int i = 0; i < 20; i++) {
            if (limiter.tryAcquire()) {
                allowed++;
            }
        }

        assertEquals(5, allowed, "With no time passing, only the bucket contents are available");
        assertEquals(15, limiter.getRejectedCount());
    }
}
