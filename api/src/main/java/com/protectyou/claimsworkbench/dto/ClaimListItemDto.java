package com.protectyou.claimsworkbench.dto;

import com.protectyou.claimsworkbench.enums.ClaimPriority;
import com.protectyou.claimsworkbench.enums.ClaimStatus;
import com.protectyou.claimsworkbench.enums.PolicyType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimListItemDto {
    private long id;
    private String claimNumber;
    private String claimantName;
    private PolicyType policyType;
    private String market;
    private ClaimStatus status;
    private ClaimPriority priority;
    private LocalDate dueDate;
    private boolean overdue;
    private String currency;
    private BigDecimal outstandingAmount;
    /** Null when the claim is not assigned yet. */
    private String adjusterName;
}
