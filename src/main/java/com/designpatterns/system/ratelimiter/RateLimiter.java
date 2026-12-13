package com.designpatterns.system.ratelimiter;

/**
 * Decides whether a request may proceed.
 * Implementations differ in how they account for time, not in what the caller does with the answer.
 */
public interface RateLimiter {

    /**
     * Asks for permission to handle one request.
     *
     * @return true if the request is allowed, false if it should be rejected or throttled
     */
    boolean tryAcquire();

    /**
     * @return how many requests could be admitted right now
     */
    int getAvailablePermits();

    /**
     * @return how many requests have been rejected since this limiter was created
     */
    long getRejectedCount();
}
