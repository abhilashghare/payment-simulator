package com.example.payment;

import com.example.payment.model.PaymentRequest;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentSimulatorApplicationTests {

	@Autowired
	private Validator validator;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	@DisplayName("rejects negative payment amount")
	void rejectsNegativePaymentAmount() throws Exception {
		mockMvc.perform(post("/payments")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"amount":-1,"currency":"GBP"}
						"""))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.errors[0].pointer").value("#/amount"))
			.andExpect(jsonPath("$.errors[0].detail").value("Amount must be a positive value"));
	}

	@Test
	void paymentAmountMustBePresentAndPositive() {
		assertEquals(1, validator.validateValue(PaymentRequest.class, "amount", null).size());
		assertEquals(1, validator.validateValue(PaymentRequest.class, "amount", BigDecimal.ZERO).size());
		assertEquals(1, validator.validateValue(PaymentRequest.class, "amount", new BigDecimal("-0.01")).size());
		assertTrue(validator.validateValue(PaymentRequest.class, "amount", new BigDecimal("0.01")).isEmpty());
	}

}
