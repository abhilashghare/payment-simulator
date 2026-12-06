package com.example.payment.model;

import java.math.BigDecimal;
import java.util.UUID;

public record StoredPayment(BigDecimal amount, String currency, UUID reference) {}