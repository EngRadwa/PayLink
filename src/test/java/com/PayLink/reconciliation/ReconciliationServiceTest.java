package com.PayLink.reconciliation;

import com.PayLink.reconciliation.domain.*;
import com.PayLink.reconciliation.repository.*;
import com.PayLink.reconciliation.service.ReconciliationService;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReconciliationServiceTest {
    @Test void flagsStatusMismatchForSupportWithoutChangingPayment() throws Exception {
        ReconciliationRunRepository runs = mock(ReconciliationRunRepository.class);
        ReconciliationDifferenceRepository diffs = mock(ReconciliationDifferenceRepository.class);
        when(runs.save(any(ReconciliationRun.class))).thenAnswer(call -> call.getArgument(0));
        when(diffs.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));
        ReconciliationService service = new ReconciliationService(runs, diffs);
        String csv = "payment_id,status,amount\nP003,SUCCESS,100.00\n";
        ReconciliationRun result = service.reconcile("settlement.csv", new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)),
                List.of(new ReconciliationService.PayLinkPaymentSnapshot("P003", "FAILED", new BigDecimal("100.00"))));
        assertEquals(1, result.getDifferenceRecords());
        verify(diffs).saveAll(argThat(list -> list.size() == 1 && list.get(0).getStatus() == ReconciliationStatus.MISMATCH));
    }

    @Test void marksUnknownPaymentForSupportReview() throws Exception {
        ReconciliationRunRepository runs = mock(ReconciliationRunRepository.class);
        ReconciliationDifferenceRepository diffs = mock(ReconciliationDifferenceRepository.class);
        when(runs.save(any(ReconciliationRun.class))).thenAnswer(call -> call.getArgument(0));
        when(diffs.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));
        ReconciliationService service = new ReconciliationService(runs, diffs);
        String csv = "payment_id,status,amount\nMISSING,SUCCESS,20.00\n";
        ReconciliationRun result = service.reconcile("settlement.csv", new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)), List.of());
        assertEquals(1, result.getDifferenceRecords());
        verify(diffs).saveAll(argThat(list -> list.size() == 1 && list.get(0).getStatus() == ReconciliationStatus.SUPPORT_REVIEW));
    }
}
