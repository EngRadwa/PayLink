package com.paylink.reconciliation;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SettlementRecord {

    private String paymentReference;
    private String biller;
    private BigDecimal amount;
    private String status;
    private LocalDate settlementDate;

    public SettlementRecord(String paymentReference, String biller,
                            BigDecimal amount, String status,
                            LocalDate settlementDate) {
        this.paymentReference = paymentReference;
        this.biller = biller;
        this.amount = amount;
        this.status = status;
        this.settlementDate = settlementDate;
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

    public LocalDate getSettlementDate() {
        return settlementDate;
    }
}
