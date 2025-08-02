
package com.insurance.ipms.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;import java.time.LocalDate;

@Entity
@Data
public class PremiumCalculation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long calculationId;

    @ManyToOne
    @JoinColumn(name = "policyId")
    private Policy policy;

    @ManyToOne
    @JoinColumn(name = "customerId")
    private Customer customer;

    private BigDecimal basePremium;
    private BigDecimal adjustedPremium; 
    private LocalDate purchaseDate; 
}