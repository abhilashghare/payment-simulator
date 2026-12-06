package com.example.payment.service;

import com.example.payment.model.PaymentRequest;
import com.example.payment.model.PaymentResult;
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

        PaymentResult firstResult = paymentService.processPayment(paymentRequest, idempotencyKey);
        PaymentResult retryResult = paymentService.processPayment(paymentRequest, idempotencyKey);

        assertNotNull(firstResult);
        assertNotNull(retryResult);
        assertEquals(firstResult.reference(), retryResult.reference());
    }
}
