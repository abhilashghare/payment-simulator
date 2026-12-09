package com.example.payment.service;

import com.example.payment.exception.IdempotencyConflictException;
import com.example.payment.model.PaymentRequest;
import com.example.payment.model.PaymentResult;
import com.example.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public PaymentResult processPayment(PaymentRequest request, String idempotencyKey) {
        UUID candidateReference = UUID.randomUUID();

        if (paymentRepository.insertIfAbsent(
                idempotencyKey, candidateReference, request.amount(), request.currency())) {
            return new PaymentResult(candidateReference, true);
        }

        var original = paymentRepository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new IllegalStateException(
                        "Payment record missing after idempotency key conflict"));

        if (original.amount().compareTo(request.amount()) != 0
                || !original.currency().equals(request.currency())) {
            throw new IdempotencyConflictException();
        }

        return new PaymentResult(original.reference(), false);
    }


}
