package com.paylink.reconciliation;

import java.util.ArrayList;
import java.util.List;

public class ReconciliationReport {

    private List<String> matchedPayments;
    private List<ReconciliationDiscrepancy> discrepancies;

    public ReconciliationReport() {
        this.matchedPayments = new ArrayList<>();
        this.discrepancies = new ArrayList<>();
    }

    public void addMatchedPayment(String paymentReference) {
        matchedPayments.add(paymentReference);
    }

    public void addDiscrepancy(ReconciliationDiscrepancy discrepancy) {
        discrepancies.add(discrepancy);
    }

    public List<String> getMatchedPayments() {
        return matchedPayments;
    }

    public List<ReconciliationDiscrepancy> getDiscrepancies() {
        return discrepancies;
    }

    public int getMatchedCount() {
        return matchedPayments.size();
    }

    public int getDiscrepancyCount() {
        return discrepancies.size();
    }

    public boolean hasDiscrepancies() {
        return !discrepancies.isEmpty();
    }
}