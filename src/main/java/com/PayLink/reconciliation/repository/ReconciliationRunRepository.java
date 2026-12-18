package com.PayLink.reconciliation.repository;
import com.PayLink.reconciliation.domain.ReconciliationRun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface ReconciliationRunRepository extends JpaRepository<ReconciliationRun,UUID> { }
