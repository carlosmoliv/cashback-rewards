package com.carlosoliveira.cashbackrewards.adapter.in.web;

import com.carlosoliveira.cashbackrewards.application.port.in.RegisterPurchaseUseCase;
import com.carlosoliveira.cashbackrewards.application.port.in.RegisterPurchaseUseCase.RegisterPurchaseCommand;
import com.carlosoliveira.cashbackrewards.domain.exception.MerchantNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/purchases")
class PurchaseController {

	private final RegisterPurchaseUseCase registerPurchase;

	PurchaseController(RegisterPurchaseUseCase registerPurchase) {
		this.registerPurchase = registerPurchase;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	PurchaseResponse register(@RequestBody PurchaseRequest request) {
		BigDecimal cashback = registerPurchase.register(new RegisterPurchaseCommand(
				request.purchaseId(), request.customerId(), request.merchantId(), request.amount()));
		return new PurchaseResponse(cashback);
	}

	@ExceptionHandler(MerchantNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	void merchantNotFound() {
	}

	record PurchaseRequest(String purchaseId, String customerId, String merchantId, BigDecimal amount) {
	}

	record PurchaseResponse(BigDecimal cashback) {
	}
}
