package com.designpatterns.system.circuitbreaker;

/**
 * Thrown when a call is rejected because the circuit is open.
 * <p>
 * This is the fast failure the pattern exists for: the caller finds out immediately instead of
 * waiting for a dependency that is already known to be unhealthy.
 */
public class CircuitOpenException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CircuitOpenException(String message) {
        super(message);
    }
}
