
package com.insurance.ipms.service;

import com.insurance.ipms.repository.PolicyRepository;
import com.insurance.ipms.repository.PremiumCalculationRepository;
import com.insurance.ipms.entity.Claim;
import com.insurance.ipms.entity.Policy;
import com.insurance.ipms.entity.PremiumCalculation;
import com.insurance.ipms.repository.ClaimRepository; // Import ClaimRepository

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class PolicyServiceImpl implements PolicyService{
    @Autowired
    private PolicyRepository policyRepository;
    @Autowired
    private  PremiumCalculationRepository premiumCalculationRepository;
    @Autowired
    private  ClaimRepository claimRepository; 

   

    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    public Optional<Policy> getPolicyById(Long id) {
        return policyRepository.findById(id);
    }

    @Transactional
    public Policy addPolicy(Policy policy) {
        if (policy.getPremiumAmount() == null || policy.getPremiumAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Premium amount must be positive.");
        }
        return policyRepository.save(policy);
    }

    @Transactional
    public Policy updatePolicy(Long id, Policy policyDetails) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found with id: " + id));
        policy.setPolicyType(policyDetails.getPolicyType());
        policy.setCoverageAmount(policyDetails.getCoverageAmount());
        policy.setPremiumAmount(policyDetails.getPremiumAmount());
        policy.setValidityStartDate(policyDetails.getValidityStartDate());
        policy.setValidityEndDate(policyDetails.getValidityEndDate());
        return policyRepository.save(policy);
    }

    @Transactional
    public void deletePolicy(Long id) {
        
        Policy policyToDelete = policyRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Policy not found with id: " + id));

        List<Claim> associatedClaims = claimRepository.findByPolicy(policyToDelete);
        claimRepository.deleteAll(associatedClaims);

        List<PremiumCalculation> associatedPremiumCalculations = premiumCalculationRepository.findByPolicy(policyToDelete);
        premiumCalculationRepository.deleteAll(associatedPremiumCalculations);

        policyRepository.deleteById(id);
    }

    public BigDecimal calculateTotalPaidPremium(PremiumCalculation premiumCalculation) {
        if (premiumCalculation == null || premiumCalculation.getPurchaseDate() == null || premiumCalculation.getAdjustedPremium() == null) {
            return BigDecimal.ZERO;
        }
        long monthsBetween = ChronoUnit.MONTHS.between(premiumCalculation.getPurchaseDate(), LocalDate.now());
        return premiumCalculation.getAdjustedPremium().multiply(BigDecimal.valueOf(monthsBetween));
    }
}