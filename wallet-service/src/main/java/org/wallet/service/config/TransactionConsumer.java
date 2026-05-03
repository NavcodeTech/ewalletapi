package org.wallet.service.config;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.wallet.service.entity.Transaction;

@Component
public class TransactionConsumer {
	@KafkaListener(topics = "wallet-transactions", groupId = "wallet-group")
    public void consume(Transaction txn) {

        System.out.println("Transaction Event Received: " + txn.getId()
                + " Amount: " + txn.getAmount());
    }
}
