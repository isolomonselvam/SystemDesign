package com.designpatterns.behavioral.state;

/**
 * One state of an order. Each state decides which actions are legal and what the next state is,
 * so the rules live next to the state they describe instead of in one large switch in the context.
 */
public interface OrderState {

    /**
     * @return the state name, as shown to clients and in the history
     */
    String getName();

    /**
     * Pays for the order.
     *
     * @param order the order being acted on
     */
    void pay(Order order);

    /**
     * Ships the order.
     *
     * @param order the order being acted on
     */
    void ship(Order order);

    /**
     * Marks the order as delivered.
     *
     * @param order the order being acted on
     */
    void deliver(Order order);

    /**
     * Cancels the order.
     *
     * @param order the order being acted on
     */
    void cancel(Order order);
}
