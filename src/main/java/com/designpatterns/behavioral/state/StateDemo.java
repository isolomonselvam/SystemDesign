package com.designpatterns.behavioral.state;

/**
 * Demo class to demonstrate the State pattern.
 * The same method calls behave differently depending on the order's current state.
 */
public class StateDemo {

    public static void main(String[] args) {
        System.out.println("=== State Pattern Demo ===\n");

        System.out.println("1. Happy path: pay -> ship -> deliver");
        Order order = new Order("ORD-1001", 149.99);
        System.out.println("   " + order);
        order.pay();
        System.out.println("   after pay():    " + order);
        order.ship();
        System.out.println("   after ship():   " + order);
        order.deliver();
        System.out.println("   after deliver(): " + order);
        System.out.println("   history: " + order.getHistory());

        System.out.println("\n2. Illegal transitions are rejected by the current state");
        Order unpaid = new Order("ORD-1002", 25.00);
        try {
            unpaid.ship();
        } catch (IllegalStateException e) {
            System.out.println("   ship() while NEW -> " + e.getMessage());
        }

        Order delivered = new Order("ORD-1003", 60.00);
        delivered.pay();
        delivered.ship();
        delivered.deliver();
        try {
            delivered.cancel();
        } catch (IllegalStateException e) {
            System.out.println("   cancel() while DELIVERED -> " + e.getMessage());
        }

        System.out.println("\n3. Cancelling before shipping");
        Order cancelledEarly = new Order("ORD-1004", 30.00);
        cancelledEarly.cancel();
        System.out.println("   " + cancelledEarly + ", paid=" + cancelledEarly.isPaid()
                + ", refunded=" + cancelledEarly.isRefunded());

        Order cancelledAfterPay = new Order("ORD-1005", 80.00);
        cancelledAfterPay.pay();
        cancelledAfterPay.cancel();
        System.out.println("   " + cancelledAfterPay + ", paid=" + cancelledAfterPay.isPaid()
                + ", refunded=" + cancelledAfterPay.isRefunded());

        System.out.println("\n4. A shipped order cannot be cancelled");
        Order shipped = new Order("ORD-1006", 55.00);
        shipped.pay();
        shipped.ship();
        try {
            shipped.cancel();
        } catch (IllegalStateException e) {
            System.out.println("   " + e.getMessage());
        }
        System.out.println("   " + shipped + ", refunded=" + shipped.isRefunded());

        System.out.println("\n5. Full history of one order");
        order.getHistory().forEach(entry -> System.out.println("   " + entry));

        System.out.println("\n=== State Pattern Demo Complete ===");
    }
}
