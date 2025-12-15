package com.banking.fraud_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.fraud_service.entity.FraudEvent;
import com.banking.fraud_service.repository.FraudEventRepository;

@RestController
@RequestMapping("/fraud")
public class FraudController {

    private final FraudEventRepository repo;

    public FraudController(FraudEventRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<FraudEvent> getAllFraudEvents() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public FraudEvent getFraudEvent(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Fraud event not found"));
    }
}
