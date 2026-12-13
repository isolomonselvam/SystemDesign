package com.designpatterns.structural.facade;

/**
 * Facade over the four subsystems needed to place an order.
 * <p>
 * The client makes one call and does not need to know that reserving stock, charging a card,
 * booking a courier and sending a confirmation are separate services. The facade also owns the
 * compensation logic: if a later step fails, the steps already taken are undone so the customer
 * is never charged for an order that will not ship.
 */
public class OrderFacade {

    private final InventoryService inventory;
    private final PaymentService payments;
    private final ShippingService shipping;
    private final NotificationService notifications;

    public OrderFacade(InventoryService inventory,
                       PaymentService payments,
                       ShippingService shipping,
                       NotificationService notifications) {
        this.inventory = inventory;
        this.payments = payments;
        this.shipping = shipping;
        this.notifications = notifications;
    }

    /**
     * Places an order: reserve stock, charge the customer, book the courier, notify the customer.
     * <p>
     * If a step fails, the earlier steps are undone: reserved stock is released and a charge is refunded.
     *
     * @param request what the customer wants
     * @return the outcome of the attempt
     */
    public OrderResult placeOrder(OrderRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Order request cannot be null");
        }

        if (!inventory.reserve(request.getSku(), request.getQuantity())) {
            return OrderResult.failed("Out of stock: " + request.getSku());
        }

        if (!payments.charge(request.getCustomer(), request.getAmount())) {
            inventory.release(request.getSku(), request.getQuantity());
            return OrderResult.failed("Payment declined for " + request.getCustomer());
        }

        String trackingNumber;
        try {
            trackingNumber = shipping.schedule(request.getSku(), request.getQuantity());
        } catch (RuntimeException e) {
            payments.refund(request.getCustomer(), request.getAmount());
            inventory.release(request.getSku(), request.getQuantity());
            return OrderResult.failed("Shipping failed: " + e.getMessage());
        }

        notifications.sendConfirmation(request.getCustomer(), trackingNumber);
        return OrderResult.ok("Order placed, tracking " + trackingNumber, trackingNumber);
    }
}
