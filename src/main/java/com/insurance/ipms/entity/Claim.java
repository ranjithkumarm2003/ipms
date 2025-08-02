
package com.insurance.ipms.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
public class Claim {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long claimId;

    @ManyToOne
    @JoinColumn(name = "policyId")
    private Policy policy;

    @ManyToOne
    @JoinColumn(name = "customerId")
    private Customer customer; 

    private BigDecimal claimAmount;

    @Enumerated(EnumType.STRING)
    private ClaimStatus claimStatus;
    private LocalDate submissionDate;
    private LocalDate settlementDate;

    public enum ClaimStatus {
        PENDING, APPROVED, REJECTED
    }
}