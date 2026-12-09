package com.example.payment.service;

import com.example.payment.model.PaymentRequest;
import com.example.payment.model.PaymentResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class PaymentServiceTest {

    @Autowired
    private PaymentService paymentService;

    @Test
    void returnsSameReferenceWhenPaymentIsRetriedWithSameKey() {
        // Implement test logic here
        PaymentRequest paymentRequest = new PaymentRequest(new BigDecimal("100.00"), "USD");
        String idempotencyKey = "unique-payment-001";

        PaymentResult firstResult = paymentService.processPayment(paymentRequest, idempotencyKey);
        PaymentResult retryResult = paymentService.processPayment(paymentRequest, idempotencyKey);

        assertNotNull(firstResult);
        assertNotNull(retryResult);
        assertEquals(firstResult.reference(), retryResult.reference());
    }
}
