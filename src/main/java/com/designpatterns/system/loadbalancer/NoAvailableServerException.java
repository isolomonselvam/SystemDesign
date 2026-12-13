package com.designpatterns.system.loadbalancer;

/**
 * Thrown when a load balancer cannot find a server to take the request.
 * This is the point where a caller should shed load or fail fast rather than queue forever.
 */
public class NoAvailableServerException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NoAvailableServerException(String message) {
        super(message);
    }
}
