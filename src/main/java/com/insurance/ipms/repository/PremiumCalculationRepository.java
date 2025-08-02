
package com.insurance.ipms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.insurance.ipms.entity.Customer;
import com.insurance.ipms.entity.Policy;
import com.insurance.ipms.entity.PremiumCalculation;

import java.util.List;
import java.util.Optional;
@Repository
public interface PremiumCalculationRepository extends JpaRepository<PremiumCalculation, Long> {
    List<PremiumCalculation> findByCustomer(Customer customer);
    Optional<PremiumCalculation> findByCustomerAndPolicyPolicyId(Customer customer, Long policyId);
    List<PremiumCalculation> findByPolicy(Policy policy); 
}