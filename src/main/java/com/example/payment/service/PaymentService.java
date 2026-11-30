package com.example.payment.service;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    public UUID processPayment() {
        // Simulate payment processing logic
        return UUID.randomUUID();
    }
}
