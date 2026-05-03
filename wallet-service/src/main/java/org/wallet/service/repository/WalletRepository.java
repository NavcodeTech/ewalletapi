package org.wallet.service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.wallet.service.entity.Wallet;

public interface WalletRepository extends JpaRepository<Wallet, Long>{

	Optional<Wallet> findByUserId(Long userId);

}
