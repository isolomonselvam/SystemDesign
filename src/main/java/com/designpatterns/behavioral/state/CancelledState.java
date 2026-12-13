package com.designpatterns.behavioral.state;

/**
 * Terminal state: the order was cancelled before it shipped. Nothing else can happen to it.
 */
public class CancelledState extends BaseOrderState {

    @Override
    public String getName() {
        return "CANCELLED";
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
