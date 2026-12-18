package com.PayLink.reconciliation.service;

import com.PayLink.reconciliation.domain.*;
import com.PayLink.reconciliation.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.*; import java.math.BigDecimal; import java.nio.charset.StandardCharsets; import java.util.*;

@Service
public class ReconciliationService {
    private final ReconciliationRunRepository runs; private final ReconciliationDifferenceRepository differences;
    public ReconciliationService(ReconciliationRunRepository runs, ReconciliationDifferenceRepository differences) { this.runs=runs;this.differences=differences; }
    @Transactional
    public ReconciliationRun reconcile(String filename, InputStream csv, List<PayLinkPaymentSnapshot> payments) throws IOException {
        Map<String,PayLinkPaymentSnapshot> paylink=new HashMap<>(); payments.forEach(p->paylink.put(p.paymentId(),p));
        ReconciliationRun run=runs.save(new ReconciliationRun(filename));
        int total=0,matched=0; List<ReconciliationDifference> found=new ArrayList<>();
        try (BufferedReader reader=new BufferedReader(new InputStreamReader(csv, StandardCharsets.UTF_8))) {
            String header=reader.readLine(); if(header==null) throw new IllegalArgumentException("Settlement CSV is empty");
            Map<String,Integer> columns=parseHeader(header);
            require(columns,"payment_id","status","amount");
            String line; while((line=reader.readLine())!=null) {
                if(line.isBlank()) continue; total++; String[] cells=line.split(",",-1);
                String id=value(cells,columns.get("payment_id")); String billerStatus=value(cells,columns.get("status"));
                BigDecimal billerAmount=new BigDecimal(value(cells,columns.get("amount")));
                PayLinkPaymentSnapshot local=paylink.get(id);
                if(local!=null && normalize(local.status()).equals(normalize(billerStatus)) && local.amount().compareTo(billerAmount)==0) { matched++; continue; }
                boolean absent=local==null; String localStatus=absent?"NOT_FOUND":local.status(); BigDecimal localAmount=absent?null:local.amount();
                ReconciliationStatus status=absent?ReconciliationStatus.SUPPORT_REVIEW:ReconciliationStatus.MISMATCH;
                found.add(new ReconciliationDifference(run.getId(),id,localStatus,billerStatus,localAmount,billerAmount,status,
                    absent?"Payment reference is missing in PayLink; manual support review required":"Status or amount differs; no automatic payment update performed"));
            }
        }
        differences.saveAll(found); run.setCounts(total,matched,found.size()); return runs.save(run);
    }
    private Map<String,Integer> parseHeader(String line) { String[] names=line.replace("\uFEFF","").toLowerCase(Locale.ROOT).split(","); Map<String,Integer> map=new HashMap<>(); for(int i=0;i<names.length;i++) map.put(names[i].trim(),i); return map; }
    private void require(Map<String,Integer> columns,String... required) { for(String name:required) if(!columns.containsKey(name)) throw new IllegalArgumentException("Missing CSV column: "+name); }
    private String value(String[] cells,int index) { if(index>=cells.length) throw new IllegalArgumentException("Malformed settlement CSV row"); return cells[index].trim(); }
    private String normalize(String status) { return status.trim().toUpperCase(Locale.ROOT); }
    public record PayLinkPaymentSnapshot(String paymentId,String status,BigDecimal amount) { }
}
