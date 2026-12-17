package com.paylink.reconciliation;

import java.math.BigDecimal;

public class MockPaymentRecord {

    private String paymentReference;
    private String biller;
    private BigDecimal amount;
    private String status;

    public MockPaymentRecord(String paymentReference, String biller,
                             BigDecimal amount, String status) {
        this.paymentReference = paymentReference;
        this.biller = biller;
        this.amount = amount;
        this.status = status;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public String getBiller() {
        return biller;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }
}
