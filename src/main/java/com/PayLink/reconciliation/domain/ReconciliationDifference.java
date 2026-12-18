package com.PayLink.reconciliation.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity @Table(name="reconciliation_differences")
public class ReconciliationDifference {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(nullable=false) private UUID runId;
    @Column(nullable=false) private String paymentId;
    @Column(nullable=false) private String paylinkStatus;
    @Column(nullable=false) private String billerStatus;
    private BigDecimal paylinkAmount;
    private BigDecimal billerAmount;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private ReconciliationStatus status;
    @Column(length=1000) private String details;
    protected ReconciliationDifference() { }
    public ReconciliationDifference(UUID runId,String paymentId,String paylinkStatus,String billerStatus,BigDecimal paylinkAmount,BigDecimal billerAmount,ReconciliationStatus status,String details) {
        this.runId=runId;this.paymentId=paymentId;this.paylinkStatus=paylinkStatus;this.billerStatus=billerStatus;this.paylinkAmount=paylinkAmount;this.billerAmount=billerAmount;this.status=status;this.details=details;
    }
    public UUID getId(){return id;} public UUID getRunId(){return runId;} public String getPaymentId(){return paymentId;} public String getPaylinkStatus(){return paylinkStatus;}
    public String getBillerStatus(){return billerStatus;} public BigDecimal getPaylinkAmount(){return paylinkAmount;} public BigDecimal getBillerAmount(){return billerAmount;}
    public ReconciliationStatus getStatus(){return status;} public String getDetails(){return details;}
}
