package com.designpatterns.structural.facade;

/**
 * Demo class to demonstrate the Facade pattern.
 * One call to OrderFacade hides four subsystems, and failures roll back cleanly.
 */
public class FacadeDemo {

    public static void main(String[] args) {
        System.out.println("=== Facade Pattern Demo ===\n");

        InventoryService inventory = new InventoryService();
        inventory.addStock("BOOK-1", 3);
        PaymentService payments = new PaymentService();
        ShippingService shipping = new ShippingService();
        NotificationService notifications = new NotificationService();
        OrderFacade facade = new OrderFacade(inventory, payments, shipping, notifications);

        System.out.println("Client code makes one call: facade.placeOrder(...)");
        System.out.println("The facade coordinates inventory, payment, shipping and notifications.\n");

        System.out.println("1. Happy path:");
        OrderResult first = facade.placeOrder(new OrderRequest("alice", "BOOK-1", 2, 49.98));
        System.out.println("   " + first);
        System.out.println("   stock left: " + inventory.getStock("BOOK-1"));
        System.out.println("   charges:    " + payments.getLedger());
        System.out.println("   shipments:  " + shipping.getShipments());
        System.out.println("   notified:   " + notifications.getSent());

        System.out.println("\n2. Payment declined (stock must be released, nothing ships):");
        payments.setFailing(true);
        OrderResult second = facade.placeOrder(new OrderRequest("bob", "BOOK-1", 1, 24.99));
        payments.setFailing(false);
        System.out.println("   " + second);
        System.out.println("   stock left: " + inventory.getStock("BOOK-1") + " (unchanged)");
        System.out.println("   charges:    " + payments.getLedger());
        System.out.println("   shipments:  " + shipping.getShipmentCount());

        System.out.println("\n3. Courier down (charge must be refunded, stock released):");
        shipping.setFailing(true);
        OrderResult third = facade.placeOrder(new OrderRequest("carol", "BOOK-1", 1, 24.99));
        shipping.setFailing(false);
        System.out.println("   " + third);
        System.out.println("   stock left: " + inventory.getStock("BOOK-1") + " (unchanged)");
        System.out.println("   charges:    " + payments.getLedger() + " (refunded)");
        System.out.println("   notified:   " + notifications.getSentCount() + " messages");

        System.out.println("\n4. Out of stock (no charge is attempted):");
        OrderResult fourth = facade.placeOrder(new OrderRequest("dave", "BOOK-1", 99, 2475.00));
        System.out.println("   " + fourth);
        System.out.println("   charges:    " + payments.getLedger());

        System.out.println("\n=== Facade Pattern Demo Complete ===");
    }
}
