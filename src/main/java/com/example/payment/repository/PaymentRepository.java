package com.example.payment.repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentRepository {

    private final JdbcTemplate jdbcTemplate;

    public PaymentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean insertIfAbsent(
            String key, UUID reference, BigDecimal amount, String currency) {
        int insertedRows = jdbcTemplate.update("""
                INSERT INTO payments (idempotency_key, payment_reference, amount, currency)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (idempotency_key) DO NOTHING
                """, key, reference, amount, currency);

        return insertedRows == 1;
    }

    public Optional<StoredPayment> findByIdempotencyKey(String key) {
        return jdbcTemplate.query("""
            SELECT payment_reference, amount, currency
            FROM payments
            WHERE idempotency_key = ?
            """,
                (row, rowNumber) -> new StoredPayment(
                        row.getObject("payment_reference", UUID.class),
                        row.getBigDecimal("amount"),
                        row.getString("currency")),
                key).stream().findFirst();
    }

    public record StoredPayment(UUID reference, BigDecimal amount, String currency) {}
}