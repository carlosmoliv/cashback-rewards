package com.carlosoliveira.cashbackrewards.adapter.out.persistence;

import com.carlosoliveira.cashbackrewards.application.port.out.MerchantRatePort;
import com.carlosoliveira.cashbackrewards.domain.exception.MerchantNotFoundException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
class MerchantPersistenceAdapter implements MerchantRatePort {

	private final MerchantJpaRepository repository;

	MerchantPersistenceAdapter(MerchantJpaRepository repository) {
		this.repository = repository;
	}

	@Override
	public BigDecimal findCashbackRatePercent(String merchantId) {
		return repository.findById(merchantId)
				.orElseThrow(() -> new MerchantNotFoundException(merchantId))
				.getCashbackRate();
	}
}
