package com.protectyou.claimsworkbench.dto;

import com.protectyou.claimsworkbench.enums.ClaimStatus;
import com.protectyou.claimsworkbench.enums.PolicyType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Worklist filters. A null filter is ignored. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimFilterDto {
    /** Only claims assigned to the logged-in user, unless this is false. */
    private Boolean mine;
    private ClaimStatus status;
    private String market;
    private PolicyType policyType;
    /** Part of a claim number or claimant name. */
    private String search;
}
