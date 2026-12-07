package com.carlosoliveira.cashbackrewards.acceptance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.BIG_DECIMAL;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Feature: Basic Cashback Calculation")
class BasicCashbackCalculationIT {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcClient jdbc;

	@Nested
	@DisplayName("Rule: Must calculate cashback as the purchase amount multiplied by the merchant's rate, rounded down to the cent")
	class CalculatesCashbackAsPercentageRoundedDown {

		@ParameterizedTest(name = "{0}")
		@CsvSource(delimiter = '|', textBlock = """
				The one where a 200.00 purchase at a 2% rate earns exactly 4.00                         | 200.00 | 2.00 | 4.00
				The one where a 59.90 purchase at a 5% rate earns 2.99, because 2.995 rounds down        |  59.90 | 5.00 | 2.99
				The one where a 100.00 purchase at a fractional 2.5% rate earns 2.50                     | 100.00 | 2.50 | 2.50
				The one where a 0.10 purchase at a 2% rate earns 0.00, because the result is below a cent |   0.10 | 2.00 | 0.00
				""")
		@DisplayName("Purchase amount x merchant rate, rounded down to the cent")
		void calculatesCashback(String example, BigDecimal amount, BigDecimal merchantRate, String expectedCashback) {
			jdbc.sql("INSERT INTO merchant (id, cashback_rate) VALUES (:id, :rate)")
					.param("id", "merchant-1")
					.param("rate", merchantRate)
					.update();

			MvcTestResult result = mvc.post().uri("/purchases")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "purchaseId": "purchase-1",
							  "customerId": "customer-1",
							  "merchantId": "merchant-1",
							  "amount": %s
							}
							""".formatted(amount.toPlainString()))
					.exchange();

			assertThat(result).hasStatus(HttpStatus.CREATED);
			assertThat(result).bodyJson().extractingPath("$.cashback")
					.convertTo(BIG_DECIMAL)
					.isEqualByComparingTo(expectedCashback);
		}
	}

	@Nested
	@DisplayName("Rule: Must use the cashback rate configured for the merchant where the purchase was made")
	class UsesTheRateConfiguredForTheMerchant {

		@ParameterizedTest(name = "{0}")
		@CsvSource(delimiter = '|', textBlock = """
				The one where Merchant A, configured at 2%, pays 2.00 on a 100.00 purchase   | merchant-a | 100.00 | 2.00
				The one where Merchant B, configured at 10%, pays 10.00 on a 100.00 purchase | merchant-b | 100.00 | 10.00
				The one where Merchant C, configured at 0%, pays 0.00 on a 100.00 purchase   | merchant-c | 100.00 | 0.00
				""")
		@DisplayName("Cashback uses the rate of the merchant where the purchase was made")
		void usesTheRateOfThePurchaseMerchant(String example, String merchantId, BigDecimal amount,
				String expectedCashback) {
			seedMerchant("merchant-a", "2.00");
			seedMerchant("merchant-b", "10.00");
			seedMerchant("merchant-c", "0.00");

			MvcTestResult result = mvc.post().uri("/purchases")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "purchaseId": "purchase-1",
							  "customerId": "customer-1",
							  "merchantId": "%s",
							  "amount": %s
							}
							""".formatted(merchantId, amount.toPlainString()))
					.exchange();

			assertThat(result).hasStatus(HttpStatus.CREATED);
			assertThat(result).bodyJson().extractingPath("$.cashback")
					.convertTo(BIG_DECIMAL)
					.isEqualByComparingTo(expectedCashback);
		}

		private void seedMerchant(String id, String ratePercent) {
			jdbc.sql("INSERT INTO merchant (id, cashback_rate) VALUES (:id, :rate)")
					.param("id", id)
					.param("rate", new BigDecimal(ratePercent))
					.update();
		}
	}

	@Nested
	@DisplayName("Rule: Must reject a purchase at a merchant that is not a partner")
	class RejectsPurchasesAtNonPartnerMerchants {

		@Test
		@DisplayName("The one where a customer buys from a merchant with no configured rate, and the purchase is rejected as \"merchant not found\"")
		void rejectsPurchaseAtMerchantWithNoConfiguredRate() {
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
}
