
package com.insurance.ipms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.insurance.ipms.entity.Claim;
import com.insurance.ipms.entity.Customer;
import com.insurance.ipms.entity.Policy;

import java.util.List;
@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByCustomer(Customer customer);
    List<Claim> findByClaimStatus(Claim.ClaimStatus status);
    List<Claim> findByPolicy(Policy policy);
}