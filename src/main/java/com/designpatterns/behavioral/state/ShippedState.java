package com.designpatterns.behavioral.state;

/**
 * The order is on its way. It can only be marked delivered: cancelling now would strand a parcel.
 */
public class ShippedState extends BaseOrderState {

    @Override
    public String getName() {
        return "SHIPPED";
    }

    @Override
    public void pay(Order order) {
        throw reject("pay for");
    }

    @Override
    public void ship(Order order) {
        throw reject("ship");
    }

    @Override
    public void deliver(Order order) {
        order.transitionTo(new DeliveredState(), "deliver");
    }

    @Override
    public void cancel(Order order) {
        throw reject("cancel");
    }
}
