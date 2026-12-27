package com.example.payment.repository;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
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
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void rejectsConcurrentDuplicateReferenceAcrossDistinctKeys() throws Exception {
        UUID reference = UUID.randomUUID();
        String firstKey = UUID.randomUUID().toString();
        String secondKey = UUID.randomUUID().toString();
        var start = new CyclicBarrier(2);

        class Attempt {
            boolean insert(String key) throws Exception {
                start.await(10, TimeUnit.SECONDS);
                try {
                    assertTrue(repository.insertIfAbsent(key, reference, BigDecimal.ONE, "USD"));
                    return true;
                } catch (DuplicateKeyException duplicate) {
                    return false;
                }
            }
        }

        try (var workers = Executors.newFixedThreadPool(2)) {
            var attempt = new Attempt();
            var first = workers.submit(() -> attempt.insert(firstKey));
            var second = workers.submit(() -> attempt.insert(secondKey));
            boolean firstWon = first.get(20, TimeUnit.SECONDS);
            boolean secondWon = second.get(20, TimeUnit.SECONDS);
            assertTrue(firstWon ^ secondWon, "Exactly one insert must succeed");
            assertEquals(1, jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM payments WHERE payment_reference = ?", Integer.class, reference));
            assertEquals(reference, repository.findByIdempotencyKey(firstWon ? firstKey : secondKey)
                    .orElseThrow().reference());
        } finally {
            // Worker commits are outside Spring's test transaction.
            jdbcTemplate.update("DELETE FROM payments WHERE payment_reference = ? AND idempotency_key IN (?, ?)",
                    reference, firstKey, secondKey);
        }
    }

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
