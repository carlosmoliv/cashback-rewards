package com.carlosoliveira.cashbackrewards.application;

import com.carlosoliveira.cashbackrewards.application.port.in.RegisterPurchaseUseCase;
import com.carlosoliveira.cashbackrewards.application.port.in.RegisterPurchaseUseCase.RegisterPurchaseCommand;
import com.carlosoliveira.cashbackrewards.application.port.out.MerchantRatePort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RegisterPurchaseService")
class RegisterPurchaseServiceTest {

	@Test
	@DisplayName("returns the purchase amount multiplied by the rate configured for the merchant")
	void appliesTheMerchantRateToThePurchaseAmount() {
		MerchantRatePort merchantRates = merchantId -> new BigDecimal("2.00");
		RegisterPurchaseUseCase useCase = new RegisterPurchaseService(merchantRates);

		BigDecimal cashback = useCase.register(
				new RegisterPurchaseCommand("purchase-1", "customer-1", "merchant-1", new BigDecimal("200.00")));

		assertThat(cashback).isEqualByComparingTo("4.00");
	}
}
