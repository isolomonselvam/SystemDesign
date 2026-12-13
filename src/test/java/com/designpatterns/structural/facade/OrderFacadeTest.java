package com.designpatterns.structural.facade;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Facade pattern implementation.
 */
class OrderFacadeTest {

    private InventoryService inventory;
    private PaymentService payments;
    private ShippingService shipping;
    private NotificationService notifications;
    private OrderFacade facade;

    @BeforeEach
    void setUp() {
        inventory = new InventoryService();
        inventory.addStock("BOOK-1", 3);
        payments = new PaymentService();
        shipping = new ShippingService();
        notifications = new NotificationService();
        facade = new OrderFacade(inventory, payments, shipping, notifications);
    }

    @Test
    @DisplayName("Should complete a valid order across all four subsystems")
    void testSuccessfulOrder() {
        OrderResult result = facade.placeOrder(new OrderRequest("alice", "BOOK-1", 2, 49.98));

        assertTrue(result.isSuccess());
        assertNotNull(result.getTrackingNumber());
        assertEquals(1, inventory.getStock("BOOK-1"));
        assertEquals(1, payments.getChargeCount());
        assertEquals(1, shipping.getShipmentCount());
        assertEquals(1, notifications.getSentCount());
    }

    @Test
    @DisplayName("Should not charge or ship when stock is unavailable")
    void testOutOfStock() {
        OrderResult result = facade.placeOrder(new OrderRequest("bob", "BOOK-1", 5, 124.95));

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Out of stock"));
        assertNull(result.getTrackingNumber());
        assertEquals(3, inventory.getStock("BOOK-1"));
        assertEquals(0, payments.getChargeCount());
        assertEquals(0, shipping.getShipmentCount());
        assertEquals(0, notifications.getSentCount());
    }

    @Test
    @DisplayName("Should fail for an unknown SKU without charging")
    void testUnknownSku() {
        OrderResult result = facade.placeOrder(new OrderRequest("bob", "MISSING", 1, 10.0));

        assertFalse(result.isSuccess());
        assertEquals(0, payments.getChargeCount());
        assertEquals(0, inventory.getStock("MISSING"));
    }

    @Test
    @DisplayName("Should release stock when payment is declined")
    void testPaymentDeclinedReleasesStock() {
        payments.setFailing(true);

        OrderResult result = facade.placeOrder(new OrderRequest("bob", "BOOK-1", 2, 49.98));

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Payment declined"));
        assertEquals(3, inventory.getStock("BOOK-1"), "Reserved stock must be returned");
        assertEquals(0, payments.getChargeCount());
        assertEquals(0, shipping.getShipmentCount());
        assertEquals(0, notifications.getSentCount());
    }

    @Test
    @DisplayName("Should refund and release stock when shipping fails")
    void testShippingFailureRollsBack() {
        shipping.setFailing(true);

        OrderResult result = facade.placeOrder(new OrderRequest("carol", "BOOK-1", 1, 24.99));

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Shipping failed"));
        assertEquals(3, inventory.getStock("BOOK-1"), "Reserved stock must be returned");
        assertEquals(0, payments.getChargeCount(), "The charge must be refunded");
        assertEquals(0, notifications.getSentCount(), "No confirmation for a failed order");
    }

    @Test
    @DisplayName("Should not notify the customer when an order fails")
    void testNoNotificationOnFailure() {
        payments.setFailing(true);
        facade.placeOrder(new OrderRequest("dave", "BOOK-1", 1, 24.99));

        assertTrue(notifications.getSent().isEmpty());
    }

    @Test
    @DisplayName("Should keep state consistent across a failure followed by a success")
    void testFailureThenSuccess() {
        payments.setFailing(true);
        assertFalse(facade.placeOrder(new OrderRequest("eve", "BOOK-1", 2, 49.98)).isSuccess());

        payments.setFailing(false);
        OrderResult second = facade.placeOrder(new OrderRequest("eve", "BOOK-1", 2, 49.98));

        assertTrue(second.isSuccess());
        assertEquals(1, inventory.getStock("BOOK-1"));
        assertEquals(1, payments.getChargeCount());
    }

    @Test
    @DisplayName("Should reject a null order request")
    void testNullRequest() {
        assertThrows(IllegalArgumentException.class, () -> facade.placeOrder(null));
    }

    @Test
    @DisplayName("Should reject invalid stock additions")
    void testInvalidStockAddition() {
        assertThrows(IllegalArgumentException.class, () -> inventory.addStock("BOOK-2", 0));
        assertThrows(IllegalArgumentException.class, () -> inventory.addStock("", 1));
    }
}
