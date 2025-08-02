
package com.insurance.ipms.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
public class Policy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long policyId;
    private String policyType;
    private BigDecimal coverageAmount; 
    private BigDecimal premiumAmount;
    private LocalDate validityStartDate;
    private LocalDate validityEndDate;
}