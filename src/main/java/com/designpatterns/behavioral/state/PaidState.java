package com.designpatterns.behavioral.state;

/**
 * The order is paid for and waiting to ship. It can be shipped, or cancelled with a refund.
 */
public class PaidState extends BaseOrderState {

    @Override
    public String getName() {
        return "PAID";
    }

    @Override
    public void pay(Order order) {
        throw reject("pay for");
    }

    @Override
    public void ship(Order order) {
        order.transitionTo(new ShippedState(), "ship");
    }

    @Override
    public void deliver(Order order) {
        throw reject("deliver");
    }

    @Override
    public void cancel(Order order) {
        order.refund();
        order.transitionTo(new CancelledState(), "cancel with refund");
    }
}
