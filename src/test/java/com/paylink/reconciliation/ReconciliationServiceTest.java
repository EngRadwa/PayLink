
package com.paylink.reconciliation;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReconciliationServiceTest {

    private final ReconciliationService service =
            new ReconciliationService();

    private SettlementRecord settlement(
            String reference, String biller, String amount, String status) {
        return new SettlementRecord(
                reference, biller, new BigDecimal(amount),
                status, LocalDate.of(2026, 12, 18));
    }

    private MockPaymentRecord payment(
            String reference, String biller, String amount, String status) {
        return new MockPaymentRecord(
                reference, biller, new BigDecimal(amount), status);
    }

    @Test
    void shouldMatchIdenticalPayments() {
        ReconciliationReport report = service.reconcile(
                List.of(settlement("PAY001", "ElectroCo", "100.00", "RECEIVED")),
                List.of(payment("PAY001", "ElectroCo", "100.00", "RECEIVED")));

        assertEquals(1, report.getMatchedCount());
        assertEquals(0, report.getDiscrepancyCount());
    }

    @Test
    void shouldDetectAmountMismatch() {
        ReconciliationReport report = service.reconcile(
                List.of(settlement("PAY001", "ElectroCo", "150.00", "RECEIVED")),
                List.of(payment("PAY001", "ElectroCo", "100.00", "RECEIVED")));

        assertEquals(DiscrepancyType.AMOUNT_MISMATCH,
                report.getDiscrepancies().get(0).getType());
    }

    @Test
    void shouldDetectBillerMismatch() {
        ReconciliationReport report = service.reconcile(
                List.of(settlement("PAY001", "AquaCo", "100.00", "RECEIVED")),
                List.of(payment("PAY001", "ElectroCo", "100.00", "RECEIVED")));

        assertEquals(DiscrepancyType.BILLER_MISMATCH,
                report.getDiscrepancies().get(0).getType());
    }

    @Test
    void shouldDetectStatusMismatch() {
        ReconciliationReport report = service.reconcile(
                List.of(settlement("PAY001", "ElectroCo", "100.00", "RECEIVED")),
                List.of(payment("PAY001", "ElectroCo", "100.00", "PENDING")));

        assertEquals(DiscrepancyType.STATUS_MISMATCH,
                report.getDiscrepancies().get(0).getType());
    }

    @Test
    void shouldFlagHardCaseSevenForSupportReview() {
        MockPaymentRecord failedPayment =
                payment("PAY007", "ElectroCo", "100.00", "FAILED");

        ReconciliationReport report = service.reconcile(
                List.of(settlement("PAY007", "ElectroCo", "100.00", "RECEIVED")),
                List.of(failedPayment));

        assertEquals(DiscrepancyType.STATUS_MISMATCH,
                report.getDiscrepancies().get(0).getType());

        assertTrue(report.getDiscrepancies().get(0)
                .getDescription().contains("Support review is required"));

        assertEquals("FAILED", failedPayment.getStatus());
    }

    @Test
    void shouldDetectPaymentMissingInPayLink() {
        ReconciliationReport report = service.reconcile(
                List.of(settlement("PAY001", "ElectroCo", "100.00", "RECEIVED")),
                List.of());

        assertEquals(DiscrepancyType.MISSING_IN_PAYLINK,
                report.getDiscrepancies().get(0).getType());
    }

    @Test
    void shouldDetectPaymentMissingInSettlement() {
        ReconciliationReport report = service.reconcile(
                List.of(),
                List.of(payment("PAY001", "ElectroCo", "100.00", "RECEIVED")));

        assertEquals(DiscrepancyType.MISSING_IN_SETTLEMENT,
                report.getDiscrepancies().get(0).getType());
    }

    @Test
    void shouldDetectDuplicateSettlementReference() {
        ReconciliationReport report = service.reconcile(
                List.of(
                        settlement("PAY001", "ElectroCo", "100.00", "RECEIVED"),
                        settlement("PAY001", "ElectroCo", "100.00", "RECEIVED")
                ),
                List.of(payment("PAY001", "ElectroCo", "100.00", "RECEIVED")));

        assertEquals(DiscrepancyType.DUPLICATE_SETTLEMENT_REFERENCE,
                report.getDiscrepancies().get(0).getType());
    }
    @Test
    void shouldDetectDuplicatePayLinkReference() {
        ReconciliationReport report = service.reconcile(
                List.of(),
                List.of(
                        payment("PAY001", "ElectroCo", "100.00", "RECEIVED"),
                        payment("PAY001", "ElectroCo", "100.00", "RECEIVED")
                ));

        assertEquals(1, report.getDiscrepancyCount());

        assertEquals(DiscrepancyType.DUPLICATE_PAYLINK_REFERENCE,
                report.getDiscrepancies().get(0).getType());
    }
}