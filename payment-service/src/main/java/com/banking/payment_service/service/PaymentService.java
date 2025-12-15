package com.banking.payment_service.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.banking.payment_service.client.AccountClient;
import com.banking.payment_service.dto.AccountResponseDTO;
import com.banking.payment_service.dto.PaymentRequestDTO;
import com.banking.payment_service.dto.PaymentResponseDTO;
import com.banking.payment_service.dto.PaymentStatusDTO;
import com.banking.payment_service.entity.Payment;
import com.banking.payment_service.kafka.PaymentEventProducer;
import com.banking.payment_service.repository.PaymentRepository;
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AccountClient accountClient;
    private final PaymentEventProducer eventProducer;

    public PaymentService(PaymentRepository paymentRepository,
                          AccountClient accountClient,
                          PaymentEventProducer eventProducer) {
        this.paymentRepository = paymentRepository;
        this.accountClient = accountClient;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public PaymentStatusDTO makePayment(PaymentRequestDTO request) {
        Optional<Payment> existing = paymentRepository.findByTransactionId(request.getTransactionId());
        if (existing.isPresent()) {
            return new PaymentStatusDTO(existing.get().getId(), existing.get().getStatus());
        }

        Payment payment = new Payment();
        payment.setUserId(request.getUserId());
        payment.setAmount(request.getAmount());
        payment.setTransactionId(request.getTransactionId());
        payment.setOperationType(request.getOperationType());
        payment.setStatus("PENDING");
        payment.setCreatedAt(LocalDateTime.now());

        try {
            String opType = request.getOperationType();
            if (!"CREDIT".equalsIgnoreCase(opType) && !"DEBIT".equalsIgnoreCase(opType)) {
                payment.setStatus("INVALID_OPERATION");
                paymentRepository.save(payment);
                eventProducer.publishPaymentEvent("payment_invalid",
                		payment.getUserId(), payment.getTransactionId(), payment.getAmount(), payment.getStatus());
                return new PaymentStatusDTO(payment.getId(), "INVALID_OPERATION");
            }

            AccountResponseDTO account = accountClient.getAccountByUserId(request.getUserId());

            if ("DEBIT".equalsIgnoreCase(opType) &&
                    account.getBalance().compareTo(request.getAmount()) < 0) {
                payment.setStatus("FAILED");
                paymentRepository.save(payment);
                eventProducer.publishPaymentEvent("payment_failed",
                		payment.getUserId(), payment.getTransactionId(), payment.getAmount(), payment.getStatus());
                return new PaymentStatusDTO(payment.getId(), "INSUFFICIENT_FUNDS");
            }

            // Update balance (credit or debit based on opType)
            accountClient.updateBalance(request.getUserId(), request.getAmount(), opType);

            payment.setStatus("SUCCESS");
            eventProducer.publishPaymentEvent("payment_success", 
                    payment.getUserId(), payment.getTransactionId(), payment.getAmount(), payment.getStatus());


        } catch (Exception e) {
            payment.setStatus("FAILED");
            eventProducer.publishPaymentEvent("payment_failed",
            		payment.getUserId(), payment.getTransactionId(), payment.getAmount(), payment.getStatus());
        }

        paymentRepository.save(payment);
        return new PaymentStatusDTO(payment.getId(), payment.getStatus());
    }

    @Transactional
    public PaymentStatusDTO retryPayment(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if ("SUCCESS".equals(payment.getStatus()) || "REFUNDED".equals(payment.getStatus())) {
            return new PaymentStatusDTO(payment.getId(), "Already processed");
        }

        try {
            String opType = payment.getOperationType();
            if (!"CREDIT".equalsIgnoreCase(opType) && !"DEBIT".equalsIgnoreCase(opType)) {
                payment.setStatus("INVALID_OPERATION");
                paymentRepository.save(payment);
                eventProducer.publishPaymentEvent("payment_invalid",
                		payment.getUserId(), payment.getTransactionId(), payment.getAmount(), payment.getStatus());
                return new PaymentStatusDTO(payment.getId(), "INVALID_OPERATION");
            }

            AccountResponseDTO account = accountClient.getAccountByUserId(payment.getUserId());

            if ("DEBIT".equalsIgnoreCase(opType) &&
                    account.getBalance().compareTo(payment.getAmount()) < 0) {
                return new PaymentStatusDTO(payment.getId(), "INSUFFICIENT_FUNDS");
            }

            accountClient.updateBalance(payment.getUserId(), payment.getAmount(), opType);
            payment.setStatus("SUCCESS");
            eventProducer.publishPaymentEvent("payment_success",
            		payment.getUserId(), payment.getTransactionId(), payment.getAmount(), payment.getStatus());

        } catch (Exception e) {
            payment.setStatus("FAILED");
            eventProducer.publishPaymentEvent("payment_failed",
            		payment.getUserId(), payment.getTransactionId(), payment.getAmount(), payment.getStatus());
        }

        paymentRepository.save(payment);
        return new PaymentStatusDTO(payment.getId(), payment.getStatus());
    }

    public List<PaymentResponseDTO> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    public List<PaymentResponseDTO> getPaymentsByUser(Long userId) {
        return paymentRepository.findAll()
                .stream()
                .filter(p -> p.getUserId().equals(userId))
                .map(this::mapToResponseDTO)
                .toList();
    }

    public List<PaymentResponseDTO> getPaymentsByStatus(String status) {
        return paymentRepository.findAll()
                .stream()
                .filter(p -> p.getStatus().equalsIgnoreCase(status))
                .map(this::mapToResponseDTO)
                .toList();
    }

    public PaymentResponseDTO getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return mapToResponseDTO(payment);
    }

    private PaymentResponseDTO mapToResponseDTO(Payment payment) {
        return new PaymentResponseDTO(
                payment.getId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getCreatedAt(),
                payment.getOperationType()
        );
    }
}