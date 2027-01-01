package org.wallet.service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.wallet.service.entity.Beneficiary;

@Repository
public interface BeneficiaryRepository
        extends JpaRepository<Beneficiary, Long> {

    List<Beneficiary> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Beneficiary> findByIdAndUserId(
            Long id,
            Long userId
    );

    boolean existsByUserIdAndBeneficiaryUserId(
            Long userId,
            Long beneficiaryUserId
    );
}
