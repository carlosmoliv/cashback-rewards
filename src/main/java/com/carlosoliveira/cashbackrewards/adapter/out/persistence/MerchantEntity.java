package com.carlosoliveira.cashbackrewards.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "merchant")
class MerchantEntity {

	@Id
	private String id;

	@Column(name = "cashback_rate", nullable = false, precision = 5, scale = 2)
	private BigDecimal cashbackRate;

	protected MerchantEntity() {
	}

	BigDecimal getCashbackRate() {
		return cashbackRate;
	}
}
