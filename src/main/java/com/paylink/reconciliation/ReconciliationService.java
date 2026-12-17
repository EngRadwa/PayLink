
package com.paylink.reconciliation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ReconciliationService {

    public ReconciliationReport reconcile(
            List<SettlementRecord> settlementRecords,
            List<MockPaymentRecord> paymentRecords) {

        ReconciliationReport report = new ReconciliationReport();

        Map<String, MockPaymentRecord> paymentsByReference =
                new HashMap<>();

        Set<String> duplicatePaymentReferences = new HashSet<>();

        for (MockPaymentRecord payment : paymentRecords) {

            String reference = payment.getPaymentReference();

            if (paymentsByReference.containsKey(reference)) {
                duplicatePaymentReferences.add(reference);
            } else {
                paymentsByReference.put(reference, payment);
            }
        }

        for (String reference : duplicatePaymentReferences) {
            report.addDiscrepancy(new ReconciliationDiscrepancy(
                    reference,
                    DiscrepancyType.DUPLICATE_PAYLINK_REFERENCE,
                    "Duplicate payment reference in PayLink records."));
        }

        Set<String> settlementReferences = new HashSet<>();

        for (SettlementRecord settlement : settlementRecords) {

            String reference = settlement.getPaymentReference();

            if (!settlementReferences.add(reference)) {
                report.addDiscrepancy(new ReconciliationDiscrepancy(
                        reference,
                        DiscrepancyType.DUPLICATE_SETTLEMENT_REFERENCE,
                        "Duplicate payment reference in settlement file."));
                continue;
            }

            if (duplicatePaymentReferences.contains(reference)) {
                continue;
            }

            MockPaymentRecord payment =
                    paymentsByReference.get(reference);

            if (payment == null) {
                report.addDiscrepancy(new ReconciliationDiscrepancy(
                        reference,
                        DiscrepancyType.MISSING_IN_PAYLINK,
                        "Payment exists in settlement but not in PayLink."));
                continue;
            }

            if (!settlement.getBiller().equalsIgnoreCase(
                    payment.getBiller())) {
                report.addDiscrepancy(new ReconciliationDiscrepancy(
                        reference,
                        DiscrepancyType.BILLER_MISMATCH,
                        "Biller does not match."));
                continue;
            }

            if (settlement.getAmount().compareTo(
                    payment.getAmount()) != 0) {
                report.addDiscrepancy(new ReconciliationDiscrepancy(
                        reference,
                        DiscrepancyType.AMOUNT_MISMATCH,
                        "Payment amount does not match."));
                continue;
            }

            if (!settlement.getStatus().equalsIgnoreCase(
                    payment.getStatus())) {

                String description = "Payment status does not match.";

                if ("RECEIVED".equalsIgnoreCase(settlement.getStatus())
                        && "FAILED".equalsIgnoreCase(payment.getStatus())) {
                    description =
                            "Settlement reports RECEIVED but PayLink records "
                            + "FAILED. Support review is required.";
                }

                report.addDiscrepancy(new ReconciliationDiscrepancy(
                        reference,
                        DiscrepancyType.STATUS_MISMATCH,
                        description));
                continue;
            }

            report.addMatchedPayment(reference);
        }

        for (MockPaymentRecord payment : paymentsByReference.values()) {

            String reference = payment.getPaymentReference();

            if (!settlementReferences.contains(reference)
                    && !duplicatePaymentReferences.contains(reference)) {
                report.addDiscrepancy(new ReconciliationDiscrepancy(
                        reference,
                        DiscrepancyType.MISSING_IN_SETTLEMENT,
                        "Payment exists in PayLink but not in settlement."));
            }
        }

        return report;
    }
}
