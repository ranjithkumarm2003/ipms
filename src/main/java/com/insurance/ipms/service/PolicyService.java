package com.insurance.ipms.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.insurance.ipms.entity.Policy;
import com.insurance.ipms.entity.PremiumCalculation;

public interface PolicyService {

	 public List<Policy> getAllPolicies();
	 public Optional<Policy> getPolicyById(Long id);
	 public Policy addPolicy(Policy policy);
	 public Policy updatePolicy(Long id, Policy policyDetails);
	 public void deletePolicy(Long id);
	 public BigDecimal calculateTotalPaidPremium(PremiumCalculation premiumCalculation);
}
