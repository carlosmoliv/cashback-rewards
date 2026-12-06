package com.carlosoliveira.cashbackrewards.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class CashbackCalculator {

	private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

	private CashbackCalculator() {
	}

	public static BigDecimal calculate(BigDecimal purchaseAmount, BigDecimal ratePercent) {
		return purchaseAmount.multiply(ratePercent).divide(ONE_HUNDRED, 2, RoundingMode.DOWN);
	}
}
