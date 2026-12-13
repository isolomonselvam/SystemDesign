package com.designpatterns.structural.facade;

/**
 * What the client wants to buy.
 */
public class OrderRequest {

    private final String customer;
    private final String sku;
    private final int quantity;
    private final double amount;

    public OrderRequest(String customer, String sku, int quantity, double amount) {
        this.customer = customer;
        this.sku = sku;
        this.quantity = quantity;
        this.amount = amount;
    }

    public String getCustomer() {
        return customer;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAmount() {
        return amount;
    }
}
