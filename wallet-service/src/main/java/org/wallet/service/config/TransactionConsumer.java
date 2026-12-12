package org.wallet.service.config;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.wallet.service.dto.TransactionResponse;
import org.wallet.service.entity.ProcessedEvent;
import org.wallet.service.entity.Transaction;
import org.wallet.service.entity.TransactionType;
import org.wallet.service.entity.Wallet;
import org.wallet.service.helper.SecurityUtil;
import org.wallet.service.repository.ProcessedEventRepository;
import org.wallet.service.repository.TransactionRepository;
import org.wallet.service.repository.WalletRepository;

@Component
public class TransactionConsumer {
	
	@Autowired
	private WalletRepository walletRepository;
	
	@Autowired
	private TransactionRepository transactionRepository;
	
	@Autowired
	private SimpMessagingTemplate messagingTemplate;
	
	@Autowired
	ProcessedEventRepository processedEventRepository;
	
	@Autowired
	NotificationProducer notificationProducer;
	 
	
	private static final Logger logger = LoggerFactory.getLogger(TransactionConsumer.class);
	
//	@RetryableTopic(
//	        attempts = "3",
//	        backOff = @org.springframework.kafka.annotation.BackOff(delay = 2000, maxDelay = 10000, multiplier = 2),
//	        topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE
//	)
//	@KafkaListener(topics = "wallet-transactions", groupId = "wallet-group")
//    public void consume(Transaction txn, Acknowledgment ack) {
//
//		logger.info("Transaction Event Received: {} Amount: {}",
//	            txn.getId(), txn.getAmount());
//
//		boolean alreadyProcessed =
//	            processedEventRepository.existsByReferenceId(txn.getReferenceId());
//
//		 if (alreadyProcessed) {
//		        logger.info("Duplicate transaction skipped");
//		        return;
//		 }
//
//		try {
//
//			Wallet wallet = walletRepository.findByUserId(txn.getReceiverId())
//	                .orElseGet(() -> {
//
//	                    Wallet newWallet = new Wallet();
//	                    newWallet.setUserId(txn.getReceiverId());
//	                    newWallet.setBalance(BigDecimal.ZERO);
//
//	                    return walletRepository.save(newWallet);
//	                });
//
//	        // validation FIRST FAIL simulationTest Should be removed after sometime
//	        if (txn.getAmount().doubleValue() > 5000) {
//
//	            txn.setStatus("FAILED");
//	            transactionRepository.save(txn);
//	            notificationProducer.publishNotification(txn);
//	            throw new RuntimeException("Limit exceeded");
//	        }
//
//	        if (txn.getType().equals(TransactionType.DEBIT)) {
//	        	// DEDUCT BALANCE
//		        wallet.setBalance(wallet.getBalance().subtract(txn.getAmount()));
//	        } else if (txn.getType().equals(TransactionType.CREDIT)) {
//		        wallet.setBalance(wallet.getBalance().add(txn.getAmount()));
//	        } else if (txn.getType().equals(TransactionType.TRANSFER)) {
//	        	Wallet senderWallet = walletRepository.findByUserId(txn.getSenderId()).get();
//	        	senderWallet.setBalance(senderWallet.getBalance().subtract(txn.getAmount()));
//	    	    wallet.setBalance(wallet.getBalance().add(txn.getAmount()));
//
//	    	    walletRepository.save(senderWallet);
//	        }
//
//	        walletRepository.save(wallet);
//
//	        // mark success AFTER wallet update
//	        txn.setStatus("SUCCESS");
//
//	        transactionRepository.save(txn);
//
//	        ProcessedEvent event =
//	                new ProcessedEvent();
//
//	        event.setReferenceId(txn.getReferenceId());
//
//	        processedEventRepository.save(event);
//
//	        notificationProducer.publishNotification(txn);
//
//	        ack.acknowledge();
//
//	    } catch (Exception ex) {
//	    	logger.error("Processing failed for txnId: {}", txn.getId(), ex);
//	        throw ex;
//	    }
//
//
//    }
	
//	@KafkaListener(
//	        topics = "wallet-transactions.DLT",
//	        groupId = "wallet-dlt-group"
//	)
//	public void consumeDlt(Transaction transaction) {
//
//	    System.out.println("MESSAGE RECEIVED IN DLT");
//	    System.out.println(transaction);
//	}
}
