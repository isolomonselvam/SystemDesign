package com.designpatterns.behavioral.state;

/**
 * Terminal state: the order arrived. Nothing else can happen to it.
 */
public class DeliveredState extends BaseOrderState {

    @Override
    public String getName() {
        return "DELIVERED";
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
        throw reject("deliver");
    }

    @Override
    public void cancel(Order order) {
        throw reject("cancel");
    }
}
