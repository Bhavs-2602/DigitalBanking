package com.banking.payment_service.dto;

import java.math.BigDecimal;

public class AccountResponseDTO {
    private Long id;
    private Long userId;
    private BigDecimal balance;
    private String type;

    public AccountResponseDTO() {}

    public AccountResponseDTO(Long id, Long userId, BigDecimal balance, String type) {
        this.id = id;
        this.userId = userId;
        this.balance = balance;
        this.type = type;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
