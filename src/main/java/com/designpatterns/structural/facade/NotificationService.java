package com.designpatterns.structural.facade;

import java.util.ArrayList;
import java.util.List;

/**
 * Subsystem 4: tells the customer what happened.
 */
public class NotificationService {

    private final List<String> sent = new ArrayList<>();

    /**
     * Sends an order confirmation.
     *
     * @param customer       the customer reference
     * @param trackingNumber the shipment tracking number
     */
    public void sendConfirmation(String customer, String trackingNumber) {
        sent.add("confirmation to " + customer + " for " + trackingNumber);
    }

    /**
     * @return the notifications sent so far
     */
    public List<String> getSent() {
        return List.copyOf(sent);
    }

    public int getSentCount() {
        return sent.size();
    }
}
