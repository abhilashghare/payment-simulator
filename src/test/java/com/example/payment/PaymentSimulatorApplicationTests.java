package com.example.payment;

import com.example.payment.model.PaymentRequest;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class PaymentSimulatorApplicationTests {

	@Autowired
	private Validator validator;

	@Test
	void contextLoads() {
	}

	@Test
	void paymentAmountMustBePresentAndPositive() {
		assertEquals(1, validator.validateValue(PaymentRequest.class, "amount", null).size());
		assertEquals(1, validator.validateValue(PaymentRequest.class, "amount", BigDecimal.ZERO).size());
		assertEquals(1, validator.validateValue(PaymentRequest.class, "amount", new BigDecimal("-0.01")).size());
		assertTrue(validator.validateValue(PaymentRequest.class, "amount", new BigDecimal("0.01")).isEmpty());
	}

}
