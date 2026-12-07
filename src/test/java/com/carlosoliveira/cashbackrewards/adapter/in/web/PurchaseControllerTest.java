package com.carlosoliveira.cashbackrewards.adapter.in.web;

import com.carlosoliveira.cashbackrewards.application.port.in.RegisterPurchaseUseCase;
import com.carlosoliveira.cashbackrewards.application.port.in.RegisterPurchaseUseCase.RegisterPurchaseCommand;
import com.carlosoliveira.cashbackrewards.domain.exception.MerchantNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.BIG_DECIMAL;
import static org.mockito.BDDMockito.given;

@WebMvcTest(PurchaseController.class)
@DisplayName("PurchaseController")
class PurchaseControllerTest {

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private RegisterPurchaseUseCase registerPurchase;

	@Test
	@DisplayName("responds 201 with the cashback earned when a purchase is registered")
	void respondsCreatedWithTheCashbackEarned() {
		given(registerPurchase.register(
				new RegisterPurchaseCommand("purchase-1", "customer-1", "merchant-1", new BigDecimal("200.00"))))
				.willReturn(new BigDecimal("4.00"));

		MvcTestResult result = mvc.post().uri("/purchases")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "purchaseId": "purchase-1",
						  "customerId": "customer-1",
						  "merchantId": "merchant-1",
						  "amount": 200.00
						}
						""")
				.exchange();

		assertThat(result).hasStatus(HttpStatus.CREATED);
		assertThat(result).bodyJson().extractingPath("$.cashback")
				.convertTo(BIG_DECIMAL)
				.isEqualByComparingTo("4.00");
	}

	@Test
	@DisplayName("responds 404 when the purchase is made at a merchant that is not a partner")
	void respondsNotFoundWhenTheMerchantIsNotAPartner() {
		given(registerPurchase.register(
				new RegisterPurchaseCommand("purchase-1", "customer-1", "unknown-merchant", new BigDecimal("100.00"))))
				.willThrow(new MerchantNotFoundException("unknown-merchant"));

		MvcTestResult result = mvc.post().uri("/purchases")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "purchaseId": "purchase-1",
						  "customerId": "customer-1",
						  "merchantId": "unknown-merchant",
						  "amount": 100.00
						}
						""")
				.exchange();

		assertThat(result).hasStatus(HttpStatus.NOT_FOUND);
	}
}
