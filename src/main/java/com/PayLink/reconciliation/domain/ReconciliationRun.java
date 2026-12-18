package com.PayLink.reconciliation.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="reconciliation_runs")
public class ReconciliationRun {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(nullable=false) private String sourceFile;
    @Column(nullable=false) private Instant startedAt=Instant.now();
    private int totalRecords;
    private int matchedRecords;
    private int differenceRecords;
    protected ReconciliationRun() { }
    public ReconciliationRun(String sourceFile) { this.sourceFile=sourceFile; }
    public void setCounts(int total, int matched, int differences) { totalRecords=total; matchedRecords=matched; differenceRecords=differences; }
    public UUID getId(){return id;} public String getSourceFile(){return sourceFile;} public Instant getStartedAt(){return startedAt;}
    public int getTotalRecords(){return totalRecords;} public int getMatchedRecords(){return matchedRecords;} public int getDifferenceRecords(){return differenceRecords;}
}
