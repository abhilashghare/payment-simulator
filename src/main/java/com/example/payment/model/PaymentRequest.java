package com.example.payment.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentRequest(
    @NotNull
    @Positive(message = "Amount must be a positive value")
    BigDecimal amount,
    @NotBlank
    String currency
) {


}
