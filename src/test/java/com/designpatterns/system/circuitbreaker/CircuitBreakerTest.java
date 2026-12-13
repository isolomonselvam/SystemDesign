package com.designpatterns.system.circuitbreaker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Unit tests for the Circuit Breaker pattern implementation.
 * Time is advanced by hand, so these tests never sleep.
 */
class CircuitBreakerTest {

    private static final Duration OPEN_WINDOW = Duration.ofSeconds(10);

    private MutableClock clock;
    private CircuitBreaker breaker;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        breaker = new CircuitBreaker("inventory", 3, 1, OPEN_WINDOW, clock);
    }

    private void fail() {
        breaker.execute(() -> {
            throw new IllegalStateException("dependency down");
        });
    }

    private String succeed() {
        return breaker.execute(() -> "ok");
    }

    @Test
    @DisplayName("Should start closed and pass successful calls through")
    void testClosedByDefault() {
        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState());
        assertEquals("ok", succeed());
        assertEquals("ok", succeed());
        assertEquals(0, breaker.getRejectedCount());
    }

    @Test
    @DisplayName("Should stay closed below the failure threshold")
    void testBelowThreshold() {
        assertThrows(IllegalStateException.class, this::fail);
        assertThrows(IllegalStateException.class, this::fail);

        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState());
        assertEquals(2, breaker.getConsecutiveFailures());
    }

    @Test
    @DisplayName("Should open once the failure threshold is reached")
    void testOpensAtThreshold() {
        for (int i = 0; i < 3; i++) {
            assertThrows(IllegalStateException.class, this::fail);
        }

        assertEquals(CircuitBreaker.State.OPEN, breaker.getState());
    }

    @Test
    @DisplayName("Should reject calls while open without touching the dependency")
    void testRejectsWhileOpen() {
        for (int i = 0; i < 3; i++) {
            assertThrows(IllegalStateException.class, this::fail);
        }

        AtomicInteger dependencyCalls = new AtomicInteger();
        Supplier<String> action = () -> {
            dependencyCalls.incrementAndGet();
            return "unreachable";
        };

        assertThrows(CircuitOpenException.class, () -> breaker.execute(action));
        assertThrows(CircuitOpenException.class, () -> breaker.execute(action));

        assertEquals(0, dependencyCalls.get(), "An open circuit must not call the dependency");
        assertEquals(2, breaker.getRejectedCount());
    }

    @Test
    @DisplayName("Should move to half-open after the open window")
    void testHalfOpenAfterWindow() {
        for (int i = 0; i < 3; i++) {
            assertThrows(IllegalStateException.class, this::fail);
        }
        assertEquals(CircuitBreaker.State.OPEN, breaker.getState());

        clock.advance(OPEN_WINDOW.minusMillis(1));
        assertEquals(CircuitBreaker.State.OPEN, breaker.getState());

        clock.advance(Duration.ofMillis(1));
        assertEquals(CircuitBreaker.State.HALF_OPEN, breaker.getState());
    }

    @Test
    @DisplayName("Should close after a successful trial call")
    void testClosesAfterTrialSuccess() {
        for (int i = 0; i < 3; i++) {
            assertThrows(IllegalStateException.class, this::fail);
        }
        clock.advance(OPEN_WINDOW);

        assertEquals("ok", succeed());

        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState());
        assertEquals(0, breaker.getConsecutiveFailures());
        assertEquals(0, breaker.getHalfOpenSuccesses());
    }

    @Test
    @DisplayName("Should reopen when the trial call fails")
    void testReopensOnTrialFailure() {
        for (int i = 0; i < 3; i++) {
            assertThrows(IllegalStateException.class, this::fail);
        }
        clock.advance(OPEN_WINDOW);
        assertEquals(CircuitBreaker.State.HALF_OPEN, breaker.getState());

        assertThrows(IllegalStateException.class, this::fail);

        assertEquals(CircuitBreaker.State.OPEN, breaker.getState());

        // The window restarts from the moment it reopened
        clock.advance(OPEN_WINDOW.minusMillis(1));
        assertEquals(CircuitBreaker.State.OPEN, breaker.getState());
        clock.advance(Duration.ofMillis(1));
        assertEquals(CircuitBreaker.State.HALF_OPEN, breaker.getState());
    }

    @Test
    @DisplayName("Should require the configured number of successes to close")
    void testSuccessThreshold() {
        CircuitBreaker patient = new CircuitBreaker("payments", 1, 3, OPEN_WINDOW, clock);

        assertThrows(IllegalStateException.class,
                () -> patient.execute(() -> {
                    throw new IllegalStateException("down");
                }));
        clock.advance(OPEN_WINDOW);

        patient.execute(() -> "ok");
        assertEquals(CircuitBreaker.State.HALF_OPEN, patient.getState());
        assertEquals(1, patient.getHalfOpenSuccesses());

        patient.execute(() -> "ok");
        assertEquals(CircuitBreaker.State.HALF_OPEN, patient.getState());

        patient.execute(() -> "ok");
        assertEquals(CircuitBreaker.State.CLOSED, patient.getState());
    }

    @Test
    @DisplayName("Should reset the failure count after a success in the closed state")
    void testSuccessResetsFailures() {
        assertThrows(IllegalStateException.class, this::fail);
        assertThrows(IllegalStateException.class, this::fail);

        succeed();
        assertEquals(0, breaker.getConsecutiveFailures());

        assertThrows(IllegalStateException.class, this::fail);
        assertThrows(IllegalStateException.class, this::fail);

        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState(),
                "Two failures either side of a success must not open a threshold-3 circuit");
    }

    @Test
    @DisplayName("Should count every failure and rejection")
    void testCounters() {
        for (int i = 0; i < 3; i++) {
            assertThrows(IllegalStateException.class, this::fail);
        }
        assertThrows(CircuitOpenException.class, () -> breaker.execute(() -> "x"));

        assertEquals(3, breaker.getTotalFailures());
        assertEquals(1, breaker.getRejectedCount());
        assertTrue(breaker.isOpen());
    }

    @Test
    @DisplayName("Should reject invalid configuration")
    void testConfigurationValidation() {
        assertThrows(IllegalArgumentException.class,
                () -> new CircuitBreaker("", 3, 1, OPEN_WINDOW, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new CircuitBreaker("x", 0, 1, OPEN_WINDOW, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new CircuitBreaker("x", 3, 0, OPEN_WINDOW, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new CircuitBreaker("x", 3, 1, Duration.ZERO, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new CircuitBreaker("x", 3, 1, null, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new CircuitBreaker("x", 3, 1, OPEN_WINDOW, null));
    }

    @Test
    @DisplayName("Should reject a null action")
    void testNullAction() {
        assertThrows(IllegalArgumentException.class, () -> breaker.execute(null));
    }
}
