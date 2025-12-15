package com.banking.payment_service.dto;

public class PaymentStatusDTO {
    private Long paymentId;
    private String status;

    public PaymentStatusDTO() {}

    public PaymentStatusDTO(Long paymentId, String status) {
        this.paymentId = paymentId;
        this.status = status;
        
    }

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

}
