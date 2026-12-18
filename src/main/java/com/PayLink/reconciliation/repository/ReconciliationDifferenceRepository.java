package com.PayLink.reconciliation.repository;
import com.PayLink.reconciliation.domain.ReconciliationDifference;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; import java.util.UUID;
public interface ReconciliationDifferenceRepository extends JpaRepository<ReconciliationDifference,UUID> { List<ReconciliationDifference> findByRunId(UUID runId); }
