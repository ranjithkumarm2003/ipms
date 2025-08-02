package com.insurance.ipms.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.insurance.ipms.entity.Claim;
import com.insurance.ipms.entity.Customer;
import com.insurance.ipms.repository.ClaimRepository;
import com.insurance.ipms.repository.CustomerRepository;
import com.insurance.ipms.repository.PolicyRepository;

public interface ClaimService {

	 public Claim submitClaim(Long policyId, Long customerId, BigDecimal claimAmount);
	 public List<Claim> getClaimsByCustomer(Customer customer);
	 public List<Claim> getAllPendingClaims();
	 public Optional<Claim> getClaimById(Long claimId);
	 public Claim updateClaimStatus(Long claimId, Claim.ClaimStatus newStatus);
}
