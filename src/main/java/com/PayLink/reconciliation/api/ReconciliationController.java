package com.PayLink.reconciliation.api;

import com.PayLink.reconciliation.domain.*; import com.PayLink.reconciliation.repository.ReconciliationDifferenceRepository;
import com.PayLink.reconciliation.service.ReconciliationService; import com.PayLink.reconciliation.service.ReconciliationService.PayLinkPaymentSnapshot;
import org.springframework.http.MediaType; import org.springframework.web.bind.annotation.*; import org.springframework.web.multipart.MultipartFile;
import java.util.*; import java.math.BigDecimal;

@RestController @RequestMapping("/api/reconciliation")
public class ReconciliationController {
    private final ReconciliationService service; private final ReconciliationDifferenceRepository differences;
    public ReconciliationController(ReconciliationService service,ReconciliationDifferenceRepository differences){this.service=service;this.differences=differences;}
    @PostMapping(value="/runs",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ReconciliationRun run(@RequestPart("file") MultipartFile file,@RequestPart("payments") List<PaymentInput> payments) throws java.io.IOException {
        List<PayLinkPaymentSnapshot> snapshots=payments.stream().map(p->new PayLinkPaymentSnapshot(p.paymentId(),p.status(),p.amount())).toList();
        return service.reconcile(Objects.requireNonNullElse(file.getOriginalFilename(),"settlement.csv"),file.getInputStream(),snapshots);
    }
    @GetMapping("/runs/{runId}/differences") public List<ReconciliationDifference> differences(@PathVariable UUID runId){return differences.findByRunId(runId);}
    public record PaymentInput(String paymentId,String status,BigDecimal amount) { }
}
