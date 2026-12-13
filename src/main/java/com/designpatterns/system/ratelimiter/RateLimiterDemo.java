package com.designpatterns.system.ratelimiter;

import java.time.Clock;
import java.time.Duration;

/**
 * Demo class to demonstrate rate limiting.
 * Shows a burst being absorbed, then throttled, then allowed again as time passes.
 */
public class RateLimiterDemo {

    public static void main(String[] args) {
        System.out.println("=== Rate Limiter Demo ===\n");

        System.out.println("1. Token bucket: capacity 3, one token per 200ms");
        RateLimiter bucket = new TokenBucketRateLimiter(3, Duration.ofMillis(200), Clock.systemUTC());
        System.out.println("   burst of 5 requests:");
        for (int i = 1; i <= 5; i++) {
            boolean allowed = bucket.tryAcquire();
            System.out.println("   request " + i + ": " + (allowed ? "ALLOWED" : "REJECTED")
                    + " (permits left: " + bucket.getAvailablePermits() + ")");
        }
        System.out.println("   rejected so far: " + bucket.getRejectedCount());

        System.out.println("\n   waiting 250ms for a token to come back...");
        sleep(250);
        System.out.println("   next request: " + (bucket.tryAcquire() ? "ALLOWED" : "REJECTED")
                + " (permits left: " + bucket.getAvailablePermits() + ")");
        System.out.println("   next request: " + (bucket.tryAcquire() ? "ALLOWED" : "REJECTED")
                + " (permits left: " + bucket.getAvailablePermits() + ")");

        System.out.println("\n   after a long quiet period the bucket refills to capacity, not beyond:");
        sleep(1_000);
        System.out.println("   permits available: " + bucket.getAvailablePermits()
                + " (capacity " + ((TokenBucketRateLimiter) bucket).getCapacity() + ")");

        System.out.println("\n2. Fixed window: 4 requests per 500ms window");
        RateLimiter window = new FixedWindowRateLimiter(4, Duration.ofMillis(500), Clock.systemUTC());
        System.out.println("   burst of 6 requests:");
        for (int i = 1; i <= 6; i++) {
            boolean allowed = window.tryAcquire();
            System.out.println("   request " + i + ": " + (allowed ? "ALLOWED" : "REJECTED")
                    + " (permits left: " + window.getAvailablePermits() + ")");
        }

        System.out.println("\n   waiting 550ms for a new window...");
        sleep(550);
        System.out.println("   permits in the new window: " + window.getAvailablePermits());
        System.out.println("   next request: " + (window.tryAcquire() ? "ALLOWED" : "REJECTED"));
        System.out.println("   rejected in total: " + window.getRejectedCount());

        System.out.println("\n3. Trade-off");
        System.out.println("   Token bucket: steady average rate, allows a burst up to the bucket size.");
        System.out.println("   Fixed window: cheapest to implement, but a caller can burst across");
        System.out.println("   a window boundary and get up to twice the limit in a short span.");

        System.out.println("\n=== Rate Limiter Demo Complete ===");
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
