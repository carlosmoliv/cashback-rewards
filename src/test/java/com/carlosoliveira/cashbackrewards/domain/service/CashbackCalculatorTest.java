package com.carlosoliveira.cashbackrewards.domain.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CashbackCalculator")
class CashbackCalculatorTest {

	@Test
	@DisplayName("calculates cashback as the purchase amount multiplied by the merchant rate percentage")
	void calculatesPercentageOfPurchaseAmount() {
		BigDecimal cashback = CashbackCalculator.calculate(new BigDecimal("200.00"), new BigDecimal("2.00"));

		assertThat(cashback).isEqualByComparingTo("4.00");
	}
}
