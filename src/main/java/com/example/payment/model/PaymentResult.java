package com.example.payment.model;

import java.util.UUID;

public record PaymentResult(UUID reference, boolean created) {}
