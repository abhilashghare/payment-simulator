package com.example.payment.resource;

import com.example.payment.model.PaymentRequest;
import com.example.payment.model.PaymentResponse;
import com.example.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/payments")
    public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest paymentRequest, @RequestHeader("Idempotency-Key") String idempotencyKey) {
        UUID reference = paymentService.processPayment(paymentRequest, idempotencyKey);
        return new PaymentResponse(reference);
    }
}