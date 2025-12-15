package com.banking.payment_service.client;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.banking.payment_service.dto.AccountResponseDTO;

@FeignClient(name = "account-service")
public interface AccountClient {
	@GetMapping("/accounts/user/{userId}")
    AccountResponseDTO getAccountByUserId(@PathVariable("userId") Long userId);
    @PutMapping("/accounts/updateBalance")
    void updateBalance(@RequestParam("userId") Long userId, @RequestParam("amount") BigDecimal amount,@RequestParam("operationType") String operationType);
}

