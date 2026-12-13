package com.designpatterns.behavioral.state;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the State pattern implementation.
 */
class OrderStateTest {

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("ORD-1001", 149.99);
    }

    @Test
    @DisplayName("Should start in the NEW state")
    void testInitialState() {
        assertEquals("NEW", order.getStateName());
        assertFalse(order.isPaid());
        assertFalse(order.isRefunded());
    }

    @Test
    @DisplayName("Should walk the happy path NEW -> PAID -> SHIPPED -> DELIVERED")
    void testHappyPath() {
        order.pay();
        assertEquals("PAID", order.getStateName());
        assertTrue(order.isPaid());

        order.ship();
        assertEquals("SHIPPED", order.getStateName());

        order.deliver();
        assertEquals("DELIVERED", order.getStateName());
    }

    @Test
    @DisplayName("Should refuse to ship an unpaid order")
    void testShipWhileNew() {
        IllegalStateException error = assertThrows(IllegalStateException.class, order::ship);
        assertTrue(error.getMessage().contains("NEW"));
        assertEquals("NEW", order.getStateName());
    }

    @Test
    @DisplayName("Should refuse to deliver an order that has not shipped")
    void testDeliverWhileNew() {
        assertThrows(IllegalStateException.class, order::deliver);
        assertEquals("NEW", order.getStateName());
    }

    @Test
    @DisplayName("Should refuse to deliver a paid order that has not shipped")
    void testDeliverWhilePaid() {
        order.pay();
        assertThrows(IllegalStateException.class, order::deliver);
        assertEquals("PAID", order.getStateName());
    }

    @Test
    @DisplayName("Should refuse a second payment")
    void testDoublePay() {
        order.pay();
        assertThrows(IllegalStateException.class, order::pay);
        assertEquals("PAID", order.getStateName());
    }

    @Test
    @DisplayName("Should cancel a new order without a refund")
    void testCancelWhileNew() {
        order.cancel();

        assertEquals("CANCELLED", order.getStateName());
        assertFalse(order.isPaid());
        assertFalse(order.isRefunded());
    }

    @Test
    @DisplayName("Should refund when a paid order is cancelled")
    void testCancelWhilePaidRefunds() {
        order.pay();
        order.cancel();

        assertEquals("CANCELLED", order.getStateName());
        assertTrue(order.isPaid());
        assertTrue(order.isRefunded());
    }

    @Test
    @DisplayName("Should refuse to cancel a shipped order")
    void testCancelWhileShipped() {
        order.pay();
        order.ship();

        IllegalStateException error = assertThrows(IllegalStateException.class, order::cancel);
        assertTrue(error.getMessage().contains("SHIPPED"));
        assertEquals("SHIPPED", order.getStateName());
        assertFalse(order.isRefunded());
    }

    @Test
    @DisplayName("Should refuse every action once delivered")
    void testDeliveredIsTerminal() {
        order.pay();
        order.ship();
        order.deliver();

        assertThrows(IllegalStateException.class, order::pay);
        assertThrows(IllegalStateException.class, order::ship);
        assertThrows(IllegalStateException.class, order::deliver);
        assertThrows(IllegalStateException.class, order::cancel);
        assertEquals("DELIVERED", order.getStateName());
    }

    @Test
    @DisplayName("Should refuse every action once cancelled")
    void testCancelledIsTerminal() {
        order.cancel();

        assertThrows(IllegalStateException.class, order::pay);
        assertThrows(IllegalStateException.class, order::ship);
        assertThrows(IllegalStateException.class, order::deliver);
        assertThrows(IllegalStateException.class, order::cancel);
        assertEquals("CANCELLED", order.getStateName());
    }

    @Test
    @DisplayName("Should record every transition in the history")
    void testHistory() {
        order.pay();
        order.ship();

        assertEquals(3, order.getHistory().size());
        assertTrue(order.getHistory().get(0).contains("NEW"));
        assertTrue(order.getHistory().get(1).contains("PAID"));
        assertTrue(order.getHistory().get(2).contains("SHIPPED"));
    }

    @Test
    @DisplayName("Should record the refund in the cancellation transition")
    void testRefundHistoryEntry() {
        order.pay();
        order.cancel();

        String last = order.getHistory().get(order.getHistory().size() - 1);
        assertTrue(last.contains("refund"), "Expected the refund to be visible in history: " + last);
    }

    @Test
    @DisplayName("Should reject an invalid order id or amount")
    void testInvalidConstruction() {
        assertThrows(IllegalArgumentException.class, () -> new Order("", 10.0));
        assertThrows(IllegalArgumentException.class, () -> new Order(null, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new Order("ORD-2", 0));
        assertThrows(IllegalArgumentException.class, () -> new Order("ORD-2", -5.0));
    }
}
