package org.wallet.service.config;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.wallet.service.entity.Transaction;

@Component
public class TransactionProducer {
	
	private final KafkaTemplate<String, Object> kafkaTemplate;

    public TransactionProducer(KafkaTemplate<String, Object> kafkaTemplate) {
		super();
		this.kafkaTemplate = kafkaTemplate;
	}

	private static final String TOPIC = "wallet-transactions";

//	@Async
//    public void publishTransaction(Transaction txn) {
//        kafkaTemplate.send(TOPIC, txn);
//    }
}
