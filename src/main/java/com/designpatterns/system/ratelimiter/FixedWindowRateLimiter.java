package com.designpatterns.system.ratelimiter;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Fixed window rate limiter.
 * <p>
 * Time is cut into windows of a fixed length, and each window allows at most
 * {@code maxRequests} requests. Simple and cheap to reason about, but a caller can spend the
 * whole allowance at the end of one window and the whole allowance at the start of the next,
 * so the effective burst across a window boundary is up to twice the limit. The token bucket
 * is the better choice when that matters.
 */
public class FixedWindowRateLimiter implements RateLimiter {

    private final int maxRequests;
    private final Duration window;
    private final Clock clock;

    private Instant windowStart;
    private int usedInWindow = 0;
    private long rejectedCount = 0;

    /**
     * @param maxRequests requests allowed per window, at least 1
     * @param window      the window length
     * @param clock       the clock used to decide when a window ends
     */
    public FixedWindowRateLimiter(int maxRequests, Duration window, Clock clock) {
        if (maxRequests < 1) {
            throw new IllegalArgumentException("Max requests must be at least 1: " + maxRequests);
        }
        if (window == null || window.isZero() || window.isNegative()) {
            throw new IllegalArgumentException("Window must be positive");
        }
        if (clock == null) {
            throw new IllegalArgumentException("Clock cannot be null");
        }
        this.maxRequests = maxRequests;
        this.window = window;
        this.clock = clock;
        this.windowStart = clock.instant();
    }

    @Override
    public synchronized boolean tryAcquire() {
        rollWindowIfNeeded();

        if (usedInWindow < maxRequests) {
            usedInWindow++;
            return true;
        }
        rejectedCount++;
        return false;
    }

    private void rollWindowIfNeeded() {
        Instant now = clock.instant();
        if (!now.isBefore(windowStart.plus(window))) {
            windowStart = now;
            usedInWindow = 0;
        }
    }

    @Override
    public synchronized int getAvailablePermits() {
        rollWindowIfNeeded();
        return Math.max(0, maxRequests - usedInWindow);
    }

    @Override
    public synchronized long getRejectedCount() {
        return rejectedCount;
    }

    public int getMaxRequests() {
        return maxRequests;
    }

    public Duration getWindow() {
        return window;
    }

    public synchronized Instant getWindowStart() {
        return windowStart;
    }
}
