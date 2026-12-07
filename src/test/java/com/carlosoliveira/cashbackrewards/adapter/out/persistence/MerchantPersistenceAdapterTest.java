package com.carlosoliveira.cashbackrewards.adapter.out.persistence;

import com.carlosoliveira.cashbackrewards.domain.exception.MerchantNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(MerchantPersistenceAdapter.class)
@DisplayName("MerchantPersistenceAdapter")
class MerchantPersistenceAdapterTest {

	@Autowired
	private MerchantPersistenceAdapter adapter;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	@DisplayName("finds the cashback rate percentage configured for a merchant")
	void findsTheRateConfiguredForTheMerchant() {
		jdbc.update("INSERT INTO merchant (id, cashback_rate) VALUES (?, ?)", "merchant-1", new BigDecimal("2.50"));

		BigDecimal ratePercent = adapter.findCashbackRatePercent("merchant-1");

		assertThat(ratePercent).isEqualByComparingTo("2.50");
	}

	@Test
	@DisplayName("fails with merchant not found when the merchant has no configured rate")
	void failsWhenTheMerchantHasNoConfiguredRate() {
		assertThatThrownBy(() -> adapter.findCashbackRatePercent("unknown-merchant"))
				.isInstanceOf(MerchantNotFoundException.class);
	}
}
