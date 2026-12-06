package com.carlosoliveira.cashbackrewards.application;

import com.carlosoliveira.cashbackrewards.application.port.in.RegisterPurchaseUseCase;
import com.carlosoliveira.cashbackrewards.application.port.out.MerchantRatePort;
import com.carlosoliveira.cashbackrewards.domain.service.CashbackCalculator;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
class RegisterPurchaseService implements RegisterPurchaseUseCase {

	private final MerchantRatePort merchantRatePort;

	RegisterPurchaseService(MerchantRatePort merchantRatePort) {
		this.merchantRatePort = merchantRatePort;
	}

	@Override
	public BigDecimal register(RegisterPurchaseCommand command) {
		BigDecimal ratePercent = merchantRatePort.findCashbackRatePercent(command.merchantId());
		return CashbackCalculator.calculate(command.amount(), ratePercent);
	}
}
