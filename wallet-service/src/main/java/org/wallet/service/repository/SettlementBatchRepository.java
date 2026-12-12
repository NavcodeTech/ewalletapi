package org.wallet.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.wallet.service.entity.SettlementBatch;

import java.util.Optional;

@Repository
public interface SettlementBatchRepository
        extends JpaRepository<SettlementBatch, Long> {

    Optional<SettlementBatch> findByBatchId(String batchId);
}
