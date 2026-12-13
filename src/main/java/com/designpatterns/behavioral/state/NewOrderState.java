package com.designpatterns.behavioral.state;

/**
 * The order exists but has not been paid for.
 * It can be paid or cancelled; it cannot ship before it is paid.
 */
public class NewOrderState extends BaseOrderState {

    @Override
    public String getName() {
        return "NEW";
    }

    @Override
    public void pay(Order order) {
        order.markPaid();
        order.transitionTo(new PaidState(), "pay");
    }

    @Override
    public void ship(Order order) {
        throw reject("ship");
    }

    @Override
    public void deliver(Order order) {
        throw reject("deliver");
    }

    @Override
    public void cancel(Order order) {
        order.transitionTo(new CancelledState(), "cancel");
    }
}
