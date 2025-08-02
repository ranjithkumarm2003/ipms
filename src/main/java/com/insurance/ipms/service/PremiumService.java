package com.insurance.ipms.service;

import java.math.BigDecimal;

public interface PremiumService {

	public BigDecimal calculatePremium(Long policyId, int age);
}
