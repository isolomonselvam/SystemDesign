package com.designpatterns.system.circuitbreaker;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demo class to demonstrate the Circuit Breaker pattern.
 * A flaky dependency is called until the breaker opens, then the trial call closes it again.
 */
public class CircuitBreakerDemo {

    public static void main(String[] args) {
        System.out.println("=== Circuit Breaker Demo ===\n");

        CircuitBreaker breaker = new CircuitBreaker(
                "inventory-service", 3, 1, Duration.ofMillis(500), java.time.Clock.systemUTC());

        AtomicInteger attempts = new AtomicInteger();

        System.out.println("Policy: open after 3 consecutive failures, stay open 500ms, "
                + "close after 1 success in half-open\n");

        System.out.println("1. The dependency is down:");
        for (int i = 1; i <= 5; i++) {
            try {
                breaker.execute(() -> {
                    attempts.incrementAndGet();
                    throw new IllegalStateException("connection refused");
                });
            } catch (CircuitOpenException e) {
                System.out.println("   call " + i + ": REJECTED (state=" + breaker.getState()
                        + ", dependency attempts so far=" + attempts.get() + ")");
                continue;
            } catch (IllegalStateException e) {
                System.out.println("   call " + i + ": failed (" + e.getMessage()
                        + "), state=" + breaker.getState()
                        + ", consecutive failures=" + breaker.getConsecutiveFailures());
            }
        }

        System.out.println("\n   Dependency attempts: " + attempts.get()
                + " (calls 4 and 5 never reached it)");
        System.out.println("   Rejected calls: " + breaker.getRejectedCount());

        System.out.println("\n2. Waiting for the open window to pass...");
        sleep(600);
        System.out.println("   state after the window: " + breaker.getState() + " (trial call allowed)");

        System.out.println("\n3. The dependency has recovered:");
        String result = breaker.execute(() -> {
            attempts.incrementAndGet();
            return "stock=42";
        });
        System.out.println("   call succeeded: " + result + ", state=" + breaker.getState());

        System.out.println("\n4. Normal traffic flows again:");
        for (int i = 0; i < 3; i++) {
            String value = breaker.execute(() -> "ok-" + System.nanoTime());
            System.out.println("   " + value + ", state=" + breaker.getState());
        }

        System.out.println("\n   total dependency attempts: " + attempts.get()
                + ", total failures: " + breaker.getTotalFailures()
                + ", rejected: " + breaker.getRejectedCount());

        System.out.println("\n=== Circuit Breaker Demo Complete ===");
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
