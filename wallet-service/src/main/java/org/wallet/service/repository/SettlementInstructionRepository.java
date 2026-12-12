package org.wallet.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.wallet.service.entity.SettlementInstruction;

import java.util.List;

@Repository
public interface SettlementInstructionRepository
        extends JpaRepository<SettlementInstruction, Long> {

    List<SettlementInstruction> findByBatchBatchId(String batchId);
}
