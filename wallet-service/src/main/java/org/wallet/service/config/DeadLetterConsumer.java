package org.wallet.service.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.wallet.service.entity.Transaction;

@Component
public class DeadLetterConsumer {
	
	private static final Logger logger = LoggerFactory.getLogger(DeadLetterConsumer.class);

//    @KafkaListener(
//            topics = "wallet-transactions.DLT",
//            groupId = "wallet-dlt-group"
//    )
//    public void consumeFailed(Transaction transaction) {
//    	logger.error("DLQ EVENT RECEIVED: {}", transaction);
//    }
}
