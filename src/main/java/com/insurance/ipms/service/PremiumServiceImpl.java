
package com.insurance.ipms.service;

import com.insurance.ipms.entity.Policy;
import com.insurance.ipms.repository.PolicyRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
public class PremiumServiceImpl implements PremiumService{
    @Autowired
    private  PolicyRepository policyRepository;

    

    public BigDecimal calculatePremium(Long policyId, int age) {
        Optional<Policy> policyOptional = policyRepository.findById(policyId);
        if (policyOptional.isEmpty()) {
            throw new IllegalArgumentException("Policy not found with ID: " + policyId);
        }
        Policy policy = policyOptional.get();

        
        BigDecimal basePremium = policy.getPremiumAmount();
        BigDecimal ageFactor = BigDecimal.valueOf(age).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal adjustedPremium = basePremium.add(basePremium.multiply(ageFactor));

       
        return adjustedPremium.setScale(2, RoundingMode.HALF_UP);
    }
}