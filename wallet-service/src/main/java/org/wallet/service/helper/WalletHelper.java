package org.wallet.service.helper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.wallet.service.config.TransactionProducer;
import org.wallet.service.dto.*;
import org.wallet.service.entity.Transaction;
import org.wallet.service.entity.TransactionType;
import org.wallet.service.entity.Wallet;
import org.wallet.service.repository.TransactionRepository;
import org.wallet.service.repository.WalletRepository;

import jakarta.transaction.Transactional;

@Service
public class WalletHelper {
	
	@Autowired
	private WalletRepository walletRepository;
	
	@Autowired
	private TransactionRepository transactionRepository;
	 
    @Autowired
    private SecurityUtil securityUtil;
    
    @Autowired
    private TransactionProducer producer;
	
	public BigDecimal getBalance() {

    	Long userId = securityUtil.getCurrentUserId();

        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

	    return wallet.getBalance();
	}
	
	@Transactional
	public TransactionResponse addMoney(BigDecimal amount) {

		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
	        throw new RuntimeException("Amount must be positive");
	    }

	    Long userId = securityUtil.getCurrentUserId();
        Wallet wallet = walletRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

	    wallet.setBalance(wallet.getBalance().add(amount));
	    walletRepository.save(wallet);

	    Transaction txn = new Transaction();

	    txn.setReceiverId(userId);
	    txn.setAmount(amount);
	    txn.setType(TransactionType.CREDIT);
	    txn.setStatus("SUCCESS");

	    txn.setCreatedAt(LocalDateTime.now().toString());
	    txn.setReferenceId(UUID.randomUUID().toString());

	    transactionRepository.save(txn);

	    return new TransactionResponse(
	            txn.getId(),
	            txn.getStatus(),
	            "Money added to wallet"
	    );
	}
	
	@Transactional
    public TransactionResponse debitMoney(BigDecimal amount) {
		
		Long userId = securityUtil.getCurrentUserId();

        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        // CHECK BALANCE
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }
        
        // CREATE TRANSACTION
        Transaction txn = new Transaction();

        txn.setSenderId(userId);
        txn.setReceiverId(userId);
        txn.setAmount(amount);
        txn.setType(TransactionType.DEBIT);
        txn.setStatus("PENDING");
        txn.setCreatedAt(LocalDateTime.now().toString());
        txn.setReferenceId(UUID.randomUUID().toString());

        transactionRepository.save(txn);

        // PUBLISH EVENT
        // producer.publishTransaction(txn);

        return new TransactionResponse(
	            txn.getId(),
	            txn.getStatus(),
	            "Transaction submitted for processing"
	    );
	}
	
	@Transactional
	public TransactionResponse transfer(Long receiverUserId, BigDecimal amount) {

	    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
	        throw new RuntimeException("Invalid amount");
	    }

	    Long sender = securityUtil.getCurrentUserId();

	    Wallet senderWallet = walletRepository.findByUserId(sender)
	            .orElseThrow(() -> new RuntimeException("Sender wallet not found"));

	    Wallet receiverWallet = walletRepository.findByUserId(receiverUserId)
	            .orElseThrow(() -> new RuntimeException("Receiver wallet not found"));

	    if (senderWallet.getBalance().compareTo(amount) < 0) {
	        throw new RuntimeException("Insufficient balance");
	    }
	    
	    Transaction txn = new Transaction();

        txn.setSenderId(sender);
        txn.setReceiverId(receiverUserId);
        txn.setAmount(amount);
        txn.setType(TransactionType.TRANSFER);
        txn.setStatus("PENDING");
        txn.setCreatedAt(LocalDateTime.now().toString());
        txn.setReferenceId(UUID.randomUUID().toString());

        transactionRepository.save(txn);
        
     // PUBLISH EVENT
        // producer.publishTransaction(txn);
        return new TransactionResponse(
	            txn.getId(),
	            txn.getStatus(),
	            "Transaction submitted for processing"
	    );
	}


	public List<TransactionHistoryResponse> getAllTransaction() {

		Long userId = securityUtil.getCurrentUserId();

		List<Transaction> transactions =
				transactionRepository
						.findBySenderIdOrReceiverIdOrderByIdDesc(userId, userId);

		return transactions.stream()
				.map(txn -> new TransactionHistoryResponse(
						txn.getId(),
						txn.getSenderId(),
						txn.getReceiverId(),
						txn.getAmount(),
						txn.getReferenceId(),
						txn.getType(),
						txn.getStatus(),
						txn.getCreatedAt()
				))
				.toList();
	}

	public TransactionResponse findTransactionById(Long transactionId) {

		Transaction txn = getCurrentUserTransactionById(transactionId);

		String message = "SUCCESS".equalsIgnoreCase(txn.getStatus())
				? "Transaction completed"
				: "Transaction not completed";

		return new TransactionResponse(
				txn.getId(),
				txn.getStatus(),
				message
		);
	}


	public List<Transaction> findTransactionByUser(Long userId) {
		List<Transaction> txnList = transactionRepository.findAllByReceiverId(userId);
		if (txnList.isEmpty())
			throw new RuntimeException("Transaction not found");
		return txnList;
		
	}

	@Transactional
	public WalletDashboardResponse createCurrentUserWallet() {
		return getOrCreateCurrentUserWallet();
	}

	@Transactional
	public WalletDashboardResponse getCurrentUserWalletDetails() {
		return getOrCreateCurrentUserWallet();
	}

	private WalletDashboardResponse getOrCreateCurrentUserWallet() {
		WalletUserPrincipal user = securityUtil.getCurrentUser();

		Wallet wallet = walletRepository.findByUserId(user.userId())
				.orElseGet(() -> {

					Wallet newWallet = new Wallet();

					newWallet.setUserId(user.userId());
					newWallet.setBalance(BigDecimal.ZERO);
					newWallet.setStatus("ACTIVE");
					newWallet.setCreatedAt(LocalDateTime.now());

					return walletRepository.save(newWallet);
				});

		return new WalletDashboardResponse(
				user.userId(),
				user.username(),
				wallet.getId(),
				wallet.getBalance()
		);
	}

	public Transaction getCurrentUserTransactionById(Long transactionId) {

		Long userId = securityUtil.getCurrentUserId();

		Transaction txn = transactionRepository.findById(transactionId)
				.orElseThrow(() -> new RuntimeException("Transaction not found"));

		boolean isOwner =
				userId.equals(txn.getSenderId()) ||
						userId.equals(txn.getReceiverId());

		if (!isOwner) {
			// Do not reveal whether another user's transaction exists.
			throw new RuntimeException("Transaction not found");
		}

		return txn;
	}


	public WalletAccountResponse getCurrentUserAccountDetails() {

		WalletUserPrincipal user = securityUtil.getCurrentUser();

		Wallet wallet = walletRepository.findByUserId(user.userId())
				.orElseThrow(() -> new RuntimeException("Wallet account not found"));

		return new WalletAccountResponse(
				user.userId(),
				user.username(),
				wallet.getId(),
				wallet.getBalance(),
				wallet.getStatus(),
				wallet.getCreatedAt()
		);
	}


}
