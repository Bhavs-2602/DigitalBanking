package com.banking.payment_service.dto;

import java.math.BigDecimal;

public class PaymentRequestDTO {
    private Long userId;
    private BigDecimal amount;
    private String transactionId;
    private String operationType;

    public PaymentRequestDTO() {}

    public PaymentRequestDTO(Long userId, BigDecimal amount, String transactionId,String operationType) {
        this.userId = userId;
        this.amount = amount;
        this.transactionId = transactionId;
        this.operationType = operationType;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

	public String getOperationType() {
		return operationType;
	}

	public void setOperationType(String operationType) {
		this.operationType = operationType;
	}
}
