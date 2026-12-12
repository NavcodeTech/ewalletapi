package org.wallet.service.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.wallet.service.entity.Transaction;

@Service
public class NotificationProducer {
	
	private final KafkaTemplate<String, Object> kafkaTemplate;

    public NotificationProducer(KafkaTemplate<String, Object> kafkaTemplate) {
		super();
		this.kafkaTemplate = kafkaTemplate;
	}

//    public void publishNotification(Transaction txn) {
//        kafkaTemplate.send("wallet-notifications",txn);
//    }
    
    
    
}
