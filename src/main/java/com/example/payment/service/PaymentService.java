package com.example.payment.service;

import com.example.payment.exception.IdempotencyConflictException;
import com.example.payment.model.PaymentRequest;
import com.example.payment.model.PaymentResult;
import com.example.payment.model.StoredPayment;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class PaymentService {

    private final ConcurrentMap<String, StoredPayment> payments = new ConcurrentHashMap<>();


    public PaymentResult processPayment(PaymentRequest paymentRequest, String idempotencyKey) {
        StoredPayment candidate = new StoredPayment(
                paymentRequest.amount(), paymentRequest.currency(), UUID.randomUUID());

        StoredPayment original = payments.putIfAbsent(idempotencyKey, candidate);

        if (original == null) {
            return new PaymentResult(candidate.reference(), true);
        }

        if (original.amount().compareTo(paymentRequest.amount()) != 0
                || !original.currency().equals(paymentRequest.currency())) {
            throw new IdempotencyConflictException();
        }

        return new PaymentResult(original.reference(), false);
    }

    public void storePayment(String idempotencyKey, StoredPayment storedPayment) {
        payments.put(idempotencyKey, storedPayment);
    }
}
