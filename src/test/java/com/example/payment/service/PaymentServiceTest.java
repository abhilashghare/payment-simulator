package com.example.payment.service;

import com.example.payment.model.PaymentRequest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PaymentServiceTest {

    @Test
    void returnsSameReferenceWhenPaymentIsRetriedWithSameKey() {
        // Implement test logic here
        PaymentService paymentService = new PaymentService();
        PaymentRequest paymentRequest = new PaymentRequest(new BigDecimal("100.00"), "USD");
        String idempotencyKey = "unique-payment-001";

        UUID firstReference = paymentService.processPayment(paymentRequest, idempotencyKey);
        UUID retryReference = paymentService.processPayment(paymentRequest, idempotencyKey);

        assertNotNull(firstReference);
        assertNotNull(retryReference);
        assertEquals(firstReference, retryReference);
    }
}
