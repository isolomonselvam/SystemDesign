package com.designpatterns.behavioral.state;

/**
 * Shared helper for states: builds the error thrown when an action is not allowed.
 * Every state uses the same wording, so a client can rely on the message shape.
 */
public abstract class BaseOrderState implements OrderState {

    /**
     * Creates the error for an action this state does not allow.
     *
     * @param action the action that was attempted, such as "ship"
     * @return the exception to throw
     */
    protected IllegalStateException reject(String action) {
        return new IllegalStateException("Cannot " + action + " an order that is " + getName());
    }
}
