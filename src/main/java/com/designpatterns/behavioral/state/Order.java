package com.designpatterns.behavioral.state;

import java.util.ArrayList;
import java.util.List;

/**
 * The context. It holds the current state, delegates every action to it, and keeps the
 * history of transitions. The transition rules themselves live in the state classes.
 */
public class Order {

    private final String id;
    private final double amount;
    private OrderState state;
    private final List<String> history = new ArrayList<>();

    private boolean paid = false;
    private boolean refunded = false;

    public Order(String id, double amount) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Order id cannot be blank");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Order amount must be positive: " + amount);
        }
        this.id = id;
        this.amount = amount;
        this.state = new NewOrderState();
        history.add("created in " + state.getName());
    }

    /**
     * Moves the order to a new state and records the transition.
     *
     * @param nextState the state to move to
     * @param event     the event that caused it
     */
    void transitionTo(OrderState nextState, String event) {
        if (nextState == null) {
            throw new IllegalArgumentException("Next state cannot be null");
        }
        this.state = nextState;
        history.add(event + " -> " + state.getName());
    }

    void markPaid() {
        this.paid = true;
    }

    void refund() {
        if (!paid) {
            throw new IllegalStateException("Cannot refund an order that was never paid");
        }
        this.refunded = true;
    }

    public void pay() {
        state.pay(this);
    }

    public void ship() {
        state.ship(this);
    }

    public void deliver() {
        state.deliver(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public String getStateName() {
        return state.getName();
    }

    public String getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public boolean isPaid() {
        return paid;
    }

    public boolean isRefunded() {
        return refunded;
    }

    /**
     * @return every state change so far, oldest first
     */
    public List<String> getHistory() {
        return List.copyOf(history);
    }

    @Override
    public String toString() {
        return "Order " + id + " [" + state.getName() + "]";
    }
}
