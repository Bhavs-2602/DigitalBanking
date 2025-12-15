package com.banking.account_service.dto;

import com.banking.account_service.entity.Account;

public class AccountResponseDTO {
    private Long accountId;
    private String type;
    private String balance;
    private UserDTO user;

    public AccountResponseDTO() {}

    public AccountResponseDTO(Account account, UserDTO user) {
        this.accountId = account.getId();
        this.type = account.getType();
        this.balance = account.getBalance().toString();
        this.user = user;
    }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getBalance() { return balance; }
    public void setBalance(String balance) { this.balance = balance; }

    public UserDTO getUser() { return user; }
    public void setUser(UserDTO user) { this.user = user; }}
