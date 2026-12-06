package com.carlosoliveira.cashbackrewards.application.port.in;

import java.math.BigDecimal;

public interface RegisterPurchaseUseCase {

	BigDecimal register(RegisterPurchaseCommand command);

	record RegisterPurchaseCommand(String purchaseId, String customerId, String merchantId, BigDecimal amount) {
	}
}
