package com.banking.fraud_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.banking.fraud_service.entity.FraudEvent;
@Repository
public interface FraudEventRepository extends JpaRepository<FraudEvent, Long> {
}
