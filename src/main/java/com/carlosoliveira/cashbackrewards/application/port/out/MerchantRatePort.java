package com.carlosoliveira.cashbackrewards.application.port.out;

import java.math.BigDecimal;

public interface MerchantRatePort {

	BigDecimal findCashbackRatePercent(String merchantId);
}
