package com.designpatterns.structural.facade;

import java.util.ArrayList;
import java.util.List;

/**
 * Subsystem 3: creates shipments and returns tracking numbers.
 */
public class ShippingService {

    private final List<String> shipments = new ArrayList<>();
    private boolean failing = false;
    private int counter = 0;

    /**
     * Makes every shipment request fail. Used by the demo and tests to simulate a courier outage.
     *
     * @param failing whether shipment requests should fail
     */
    public void setFailing(boolean failing) {
        this.failing = failing;
    }

    /**
     * Schedules a shipment.
     *
     * @param sku      product identifier
     * @param quantity units to ship
     * @return the tracking number
     * @throws IllegalStateException if the courier is unavailable
     */
    public String schedule(String sku, int quantity) {
        if (failing) {
            throw new IllegalStateException("Courier API unavailable");
        }
        counter++;
        String trackingNumber = String.format("TRK-%04d", counter);
        shipments.add(trackingNumber + " " + sku + " x" + quantity);
        return trackingNumber;
    }

    /**
     * @return the shipments created so far
     */
    public List<String> getShipments() {
        return List.copyOf(shipments);
    }

    public int getShipmentCount() {
        return shipments.size();
    }
}
