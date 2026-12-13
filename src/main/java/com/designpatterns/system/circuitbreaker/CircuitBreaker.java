package com.designpatterns.system.circuitbreaker;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Supplier;

/**
 * A circuit breaker around a call to a dependency that can fail.
 * <p>
 * The breaker has three states:
 * <ul>
 *   <li><b>CLOSED</b> - calls go through. Consecutive failures are counted.</li>
 *   <li><b>OPEN</b> - calls are rejected immediately without touching the dependency.</li>
 *   <li><b>HALF_OPEN</b> - after the open window has passed, a limited number of trial calls
 *       go through. Enough successes close the circuit; one failure opens it again.</li>
 * </ul>
 * Time is read from an injected {@link Clock}, so the open window can be tested without sleeping.
 */
public class CircuitBreaker {

    /**
     * The three breaker states.
     */
    public enum State {
        CLOSED, OPEN, HALF_OPEN
    }

    private final String name;
    private final int failureThreshold;
    private final int successThreshold;
    private final Duration openDuration;
    private final Clock clock;

    private State state = State.CLOSED;
    private int consecutiveFailures = 0;
    private int halfOpenSuccesses = 0;
    private Instant openedAt;
    private long rejectedCount = 0;
    private long totalFailures = 0;

    /**
     * Creates a breaker with a default policy: open after 3 consecutive failures,
     * close after 2 successes in half-open, stay open for 10 seconds.
     *
     * @param name the dependency name, used in messages
     */
    public CircuitBreaker(String name) {
        this(name, 3, 2, Duration.ofSeconds(10), Clock.systemUTC());
    }

    /**
     * @param name              the dependency name, used in messages
     * @param failureThreshold  consecutive failures that open the circuit, at least 1
     * @param successThreshold  successes in half-open that close the circuit, at least 1
     * @param openDuration      how long the circuit stays open before allowing a trial call
     * @param clock             the clock used to measure the open window
     */
    public CircuitBreaker(String name,
                          int failureThreshold,
                          int successThreshold,
                          Duration openDuration,
                          Clock clock) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Breaker name cannot be blank");
        }
        if (failureThreshold < 1) {
            throw new IllegalArgumentException("Failure threshold must be at least 1: " + failureThreshold);
        }
        if (successThreshold < 1) {
            throw new IllegalArgumentException("Success threshold must be at least 1: " + successThreshold);
        }
        if (openDuration == null || openDuration.isNegative() || openDuration.isZero()) {
            throw new IllegalArgumentException("Open duration must be positive");
        }
        if (clock == null) {
            throw new IllegalArgumentException("Clock cannot be null");
        }
        this.name = name;
        this.failureThreshold = failureThreshold;
        this.successThreshold = successThreshold;
        this.openDuration = openDuration;
        this.clock = clock;
    }

    /**
     * Runs a call through the breaker.
     *
     * @param action the call to the dependency
     * @param <T>    the result type
     * @return whatever the action returned
     * @throws CircuitOpenException if the circuit is open and the call was rejected
     */
    public <T> T execute(Supplier<T> action) {
        if (action == null) {
            throw new IllegalArgumentException("Action cannot be null");
        }
        refreshState();

        if (state == State.OPEN) {
            rejectedCount++;
            throw new CircuitOpenException(
                    "Circuit " + name + " is OPEN, call rejected without reaching the dependency");
        }

        try {
            T result = action.get();
            recordSuccess();
            return result;
        } catch (RuntimeException e) {
            recordFailure();
            throw e;
        }
    }

    /**
     * Moves OPEN to HALF_OPEN once the open window has passed.
     */
    private void refreshState() {
        if (state == State.OPEN && !clock.instant().isBefore(openedAt.plus(openDuration))) {
            state = State.HALF_OPEN;
            halfOpenSuccesses = 0;
        }
    }

    private void recordSuccess() {
        if (state == State.HALF_OPEN) {
            halfOpenSuccesses++;
            if (halfOpenSuccesses >= successThreshold) {
                state = State.CLOSED;
                consecutiveFailures = 0;
                halfOpenSuccesses = 0;
                openedAt = null;
            }
            return;
        }
        consecutiveFailures = 0;
    }

    private void recordFailure() {
        totalFailures++;
        if (state == State.HALF_OPEN) {
            open();
            return;
        }
        consecutiveFailures++;
        if (consecutiveFailures >= failureThreshold) {
            open();
        }
    }

    private void open() {
        state = State.OPEN;
        openedAt = clock.instant();
        halfOpenSuccesses = 0;
        consecutiveFailures = 0;
    }

    public State getState() {
        refreshState();
        return state;
    }

    public String getName() {
        return name;
    }

    /**
     * @return how many calls were rejected while the circuit was open
     */
    public long getRejectedCount() {
        return rejectedCount;
    }

    /**
     * @return how many calls have failed since this breaker was created
     */
    public long getTotalFailures() {
        return totalFailures;
    }

    /**
     * @return consecutive failures counted in the CLOSED state
     */
    public int getConsecutiveFailures() {
        return consecutiveFailures;
    }

    /**
     * @return successes recorded in the current HALF_OPEN window
     */
    public int getHalfOpenSuccesses() {
        return halfOpenSuccesses;
    }

    public boolean isOpen() {
        return getState() == State.OPEN;
    }

    @Override
    public String toString() {
        return "CircuitBreaker[" + name + ", state=" + getState() + "]";
    }
}
