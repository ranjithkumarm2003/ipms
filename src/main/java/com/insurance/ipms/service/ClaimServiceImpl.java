
package com.insurance.ipms.service;

import com.insurance.ipms.entity.Claim;
import com.insurance.ipms.entity.Customer;
import com.insurance.ipms.entity.Policy;
import com.insurance.ipms.repository.ClaimRepository;
import com.insurance.ipms.repository.CustomerRepository;
import com.insurance.ipms.repository.PolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ClaimServiceImpl implements ClaimService{

    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;
    private final CustomerRepository customerRepository;

    public ClaimServiceImpl(ClaimRepository claimRepository, PolicyRepository policyRepository, CustomerRepository customerRepository) {
        this.claimRepository = claimRepository;
        this.policyRepository = policyRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public Claim submitClaim(Long policyId, Long customerId, BigDecimal claimAmount) {
        Optional<Policy> policy = policyRepository.findById(policyId);
        Optional<Customer> customer = customerRepository.findById(customerId);

        if (policy.isEmpty() || customer.isEmpty()) {
            throw new IllegalArgumentException("Policy or Customer not found.");
        }

        // Validate claims against policy terms. [cite: 17]
        // Example: Claim amount should not exceed coverage amount
        if (claimAmount.compareTo(policy.get().getCoverageAmount()) > 0) {
            throw new IllegalArgumentException("Claim amount exceeds policy coverage.");
        }

        Claim newClaim = new Claim();
        newClaim.setPolicy(policy.get());
        newClaim.setCustomer(customer.get());
        newClaim.setClaimAmount(claimAmount);
        newClaim.setClaimStatus(Claim.ClaimStatus.PENDING);
        newClaim.setSubmissionDate(LocalDate.now());
        return claimRepository.save(newClaim);
    }

    public List<Claim> getClaimsByCustomer(Customer customer) {
        return claimRepository.findByCustomer(customer);
    }

    public List<Claim> getAllPendingClaims() {
        return claimRepository.findByClaimStatus(Claim.ClaimStatus.PENDING);
    }

    public Optional<Claim> getClaimById(Long claimId) {
        return claimRepository.findById(claimId);
    }

    @Transactional
    public Claim updateClaimStatus(Long claimId, Claim.ClaimStatus newStatus) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found with id: " + claimId));
        claim.setClaimStatus(newStatus);
        if (newStatus.equals(Claim.ClaimStatus.APPROVED) || newStatus.equals(Claim.ClaimStatus.REJECTED)) {
            claim.setSettlementDate(LocalDate.now());
        }
        return claimRepository.save(claim);
    }
}