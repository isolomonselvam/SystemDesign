package com.designpatterns.system.ratelimiter;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Token bucket rate limiter.
 * <p>
 * A bucket holds up to {@code capacity} tokens and gains one token every {@code refillInterval}.
 * Each request takes a token; a request with no token available is rejected. This allows a short
 * burst up to the bucket size while enforcing a steady average rate over time.
 * <p>
 * The clock is injected, so the refill behaviour is tested by moving time rather than sleeping.
 */
public class TokenBucketRateLimiter implements RateLimiter {

    private final int capacity;
    private final Duration refillInterval;
    private final Clock clock;

    private double tokens;
    private Instant lastRefill;
    private long rejectedCount = 0;

    /**
     * @param capacity       maximum tokens in the bucket, at least 1
     * @param refillInterval time to regain one token
     * @param clock          the clock used to measure elapsed time
     */
    public TokenBucketRateLimiter(int capacity, Duration refillInterval, Clock clock) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1: " + capacity);
        }
        if (refillInterval == null || refillInterval.isZero() || refillInterval.isNegative()) {
            throw new IllegalArgumentException("Refill interval must be positive");
        }
        if (clock == null) {
            throw new IllegalArgumentException("Clock cannot be null");
        }
        this.capacity = capacity;
        this.refillInterval = refillInterval;
        this.clock = clock;
        this.tokens = capacity;
        this.lastRefill = clock.instant();
    }

    @Override
    public synchronized boolean tryAcquire() {
        refill();

        if (tokens >= 1.0) {
            tokens -= 1.0;
            return true;
        }
        rejectedCount++;
        return false;
    }

    /**
     * Adds the tokens earned since the last refill, capped at the bucket size.
     * Fractional tokens are kept, so a half-elapsed interval is not wasted.
     */
    private void refill() {
        Instant now = clock.instant();
        long elapsedMillis = Duration.between(lastRefill, now).toMillis();
        if (elapsedMillis <= 0) {
            return;
        }
        double tokensPerMilli = 1.0 / refillInterval.toMillis();
        tokens = Math.min(capacity, tokens + (elapsedMillis * tokensPerMilli));
        lastRefill = now;
    }

    @Override
    public synchronized int getAvailablePermits() {
        refill();
        return (int) Math.floor(tokens);
    }

    @Override
    public synchronized long getRejectedCount() {
        return rejectedCount;
    }

    public int getCapacity() {
        return capacity;
    }

    public Duration getRefillInterval() {
        return refillInterval;
    }
}
