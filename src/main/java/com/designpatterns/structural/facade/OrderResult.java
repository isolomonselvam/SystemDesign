package com.designpatterns.structural.facade;

/**
 * The outcome of a placeOrder() call: success or failure, plus a human readable reason.
 */
public class OrderResult {

    private final boolean success;
    private final String message;
    private final String trackingNumber;

    private OrderResult(boolean success, String message, String trackingNumber) {
        this.success = success;
        this.message = message;
        this.trackingNumber = trackingNumber;
    }

    public static OrderResult ok(String message, String trackingNumber) {
        return new OrderResult(true, message, trackingNumber);
    }

    public static OrderResult failed(String message) {
        return new OrderResult(false, message, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    @Override
    public String toString() {
        return (success ? "OK: " : "FAILED: ") + message;
    }
}
