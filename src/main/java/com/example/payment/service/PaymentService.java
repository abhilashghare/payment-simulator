package com.example.payment.service;

import com.example.payment.model.PaymentRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class PaymentService {

    private final ConcurrentMap<String, UUID> paymentReferences = new ConcurrentHashMap<>();


    public UUID processPayment(PaymentRequest paymentRequest, String idempotencyKey) {
        // Simulate payment processing logic
        return paymentReferences.computeIfAbsent(idempotencyKey, key -> UUID.randomUUID());
    }
}
