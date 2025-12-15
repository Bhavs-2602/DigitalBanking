package com.banking.fraud_service.kafka;

import org.json.JSONObject;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.banking.fraud_service.entity.FraudEvent;
import com.banking.fraud_service.service.FraudDetectionService;
@Component
public class PaymentEventConsumer {
	private final FraudDetectionService fraudService;

    public PaymentEventConsumer(FraudDetectionService fraudService) {
        this.fraudService = fraudService;
    }

    @KafkaListener(topics = {"payment_success", "payment_failed", "payment_invalid"},
                   groupId = "fraud-service-group")
    public void consumePaymentEvent(String message) {
        System.out.println("🚨 Fraud Service Received: " + message);

        try {
            
            JSONObject json = new JSONObject(message);

            String transactionId = json.getString("transactionId");
            Long userId = json.getLong("userId");
            double amount = json.getDouble("amount");
            String status = json.getString("status");

            FraudEvent event = fraudService.analyzePayment(transactionId, userId, amount, status);
            System.out.println("Fraud analysis stored: " + event.getStatus() + " (" + event.getReason() + ")");

        } catch (Exception e) {
            System.err.println("Error processing event: " + e.getMessage());
        }
    }
}
