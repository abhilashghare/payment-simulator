package com.example.payment.repository;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class PaymentRepositoryTest {

    @Autowired
    private PaymentRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void keepsOriginalReferenceWhenKeyAlreadyExists() {
        String key = UUID.randomUUID().toString();
        UUID originalReference = UUID.randomUUID();
        UUID retryReference = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("100.00");

        assertTrue(repository.insertIfAbsent(key, originalReference, amount, "USD"));
        assertFalse(repository.insertIfAbsent(key, retryReference, amount, "USD"));

        var stored = repository.findByIdempotencyKey(key).orElseThrow();

        assertEquals(originalReference, stored.reference());
        assertEquals(0, amount.compareTo(stored.amount()));
        assertEquals("USD", stored.currency());

    }
}