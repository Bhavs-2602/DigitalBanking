package com.banking.payment_service.kafka;

import java.math.BigDecimal;

import org.json.JSONObject;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public PaymentEventProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPaymentEvent(String topic, Long userId, String transactionId, BigDecimal amount, String status) {
        JSONObject json = new JSONObject();
        json.put("userId", userId);
        json.put("transactionId", transactionId);
        json.put("amount", amount);
        json.put("status", status);

        kafkaTemplate.send(topic, json.toString());
    }
}
