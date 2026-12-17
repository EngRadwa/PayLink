package com.paylink.reconciliation;

public class ReconciliationDiscrepancy {

    private String paymentReference;
    private DiscrepancyType type;
    private String description;

    public ReconciliationDiscrepancy(String paymentReference,
                                     DiscrepancyType type,
                                     String description) {
        this.paymentReference = paymentReference;
        this.type = type;
        this.description = description;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public DiscrepancyType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }
}
