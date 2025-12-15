package com.banking.fraud_service.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.banking.fraud_service.entity.FraudEvent;
import com.banking.fraud_service.repository.FraudEventRepository;
@Service
public class FraudDetectionService {
	private final FraudEventRepository fraudRepo;
    private static final double MAX_TRANSACTION_LIMIT = 100000.0; // ₹1,00,000
    private static final int MAX_FAILURES = 3; // if more than 3 failures => suspicious

    public FraudDetectionService(FraudEventRepository fraudRepo) {
        this.fraudRepo = fraudRepo;
    }

    public FraudEvent analyzePayment(String transactionId, Long userId, double amount, String status) {
        FraudEvent fraudEvent = new FraudEvent();
        fraudEvent.setTransactionId(transactionId);
        fraudEvent.setUserId(userId);
        fraudEvent.setDetectedAt(LocalDateTime.now());

        if (amount > MAX_TRANSACTION_LIMIT) {
            fraudEvent.setStatus("SUSPECTED");
            fraudEvent.setReason("Transaction exceeds max limit: " + amount);
        } else if ("FAILED".equalsIgnoreCase(status)) {
            fraudEvent.setStatus("SUSPECTED");
            fraudEvent.setReason("Repeated failed transactions may indicate fraud");
        } else {
            fraudEvent.setStatus("CLEAN");
            fraudEvent.setReason("Transaction within safe limits");
        }

        return fraudRepo.save(fraudEvent);
    }
}
