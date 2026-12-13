package com.designpatterns.structural.facade;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Subsystem 1: keeps track of stock and reserves units for an order.
 */
public class InventoryService {

    private final Map<String, Integer> stock = new LinkedHashMap<>();

    /**
     * Adds units of a product to stock.
     *
     * @param sku      product identifier
     * @param quantity units to add
     */
    public void addStock(String sku, int quantity) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU cannot be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        }
        stock.merge(sku, quantity, Integer::sum);
    }

    public int getStock(String sku) {
        return stock.getOrDefault(sku, 0);
    }

    /**
     * Reserves units for an order.
     *
     * @param sku      product identifier
     * @param quantity units to reserve
     * @return true if the units were available and are now reserved
     */
    public boolean reserve(String sku, int quantity) {
        int available = getStock(sku);
        if (quantity <= 0 || available < quantity) {
            return false;
        }
        stock.put(sku, available - quantity);
        return true;
    }

    /**
     * Puts reserved units back on the shelf when an order cannot be completed.
     *
     * @param sku      product identifier
     * @param quantity units to return
     */
    public void release(String sku, int quantity) {
        stock.merge(sku, quantity, Integer::sum);
    }
}
