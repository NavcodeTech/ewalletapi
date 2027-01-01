package org.wallet.service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.wallet.service.entity.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long>{
	List<Transaction> findBySenderIdOrReceiverId(Long senderId, Long receiverId);

	Optional<Transaction> findByReceiverId(Long userId);

	List<Transaction> findAllByReceiverId(Long userId);

	List<Transaction> findBySenderIdOrReceiverIdOrderByIdDesc(
			Long senderId,
			Long receiverId
	);
}
