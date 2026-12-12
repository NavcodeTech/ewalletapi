package org.wallet.service.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.wallet.service.dto.TransactionEvent;
import org.wallet.service.dto.TransactionResponse;
import org.wallet.service.entity.Transaction;

@Service
public class NotificationConsumer {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private EmailService emailService;

//    @KafkaListener(
//            topics = "wallet-notifications",
//            groupId = "notification-group"
//    )
//    public void consume(Transaction txn) {
//    	 System.out.println("NOTIFICATION RECEIVED: " + txn.getId());
//        // WEBSOCKET
//        messagingTemplate.convertAndSend(
//                "/topic/notifications",
//                new TransactionResponse(
//                        txn.getId(),
//                        txn.getStatus(),
//                        "Transaction completed"
//                )
//        );
//        // EMAIL
//        sendEmail(txn);
//    }

    private void sendEmail(Transaction txn) {
    	
    	 emailService.sendEmail(
    	            "ernaveen2708@gmail.com",
    	            "Transaction Alert",
    	            "Amount credited: " + txn.getAmount()
    	    );

        System.out.println(
                "EMAIL SENT FOR TXN: "
                + txn.getId()
        );
        
    }
}
