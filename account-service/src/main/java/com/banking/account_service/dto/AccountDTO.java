package com.banking.account_service.dto;

import java.math.BigDecimal;

public class AccountDTO {
	private Long userId;
    private BigDecimal balance;
    private String type;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
