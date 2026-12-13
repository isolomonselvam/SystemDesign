package com.designpatterns.structural.facade;

import java.util.ArrayList;
import java.util.List;

/**
 * Subsystem 2: charges customers and refunds them.
 */
public class PaymentService {

    private final List<String> ledger = new ArrayList<>();
    private boolean failing = false;

    /**
     * Makes every charge fail. Used by the demo and tests to simulate a declined card.
     *
     * @param failing whether charges should fail
     */
    public void setFailing(boolean failing) {
        this.failing = failing;
    }

    /**
     * Charges a customer.
     *
     * @param customer the customer reference
     * @param amount   the amount to charge
     * @return true if the charge succeeded
     */
    public boolean charge(String customer, double amount) {
        if (failing || amount <= 0) {
            return false;
        }
        ledger.add(customer + ":" + amount);
        return true;
    }

    /**
     * Reverses a charge.
     *
     * @param customer the customer reference
     * @param amount   the amount to refund
     * @return true if a matching charge was found and removed
     */
    public boolean refund(String customer, double amount) {
        return ledger.remove(customer + ":" + amount);
    }

    /**
     * @return the charges currently on the books
     */
    public List<String> getLedger() {
        return List.copyOf(ledger);
    }

    public int getChargeCount() {
        return ledger.size();
    }
}
