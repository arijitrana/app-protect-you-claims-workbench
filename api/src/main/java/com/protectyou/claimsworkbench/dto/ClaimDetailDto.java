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
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimDetailDto {
    private long id;
    private String claimNumber;
    private ClaimStatus status;
    private ClaimPriority priority;
    /** Where the claim can go next. Empty when it is closed. */
    private List<ClaimStatus> nextStatuses;
    private LocalDate incidentDate;
    private LocalDate reportedDate;
    private LocalDate dueDate;
    private boolean overdue;
    private String incidentLocation;
    private String description;
    private String currency;
    private BigDecimal reserveAmount;
    private BigDecimal paidAmount;
    private BigDecimal outstandingAmount;
    /** Null when the claim is not assigned yet. */
    private String adjusterName;
    private ClaimantDto claimant;
    private PolicyDto policy;
    private LocalDateTime updatedOn;
    /** Sent back with an update, so a change based on old data can be rejected. */
    private long version;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClaimantDto {
        private String name;
        private String email;
        private String phone;
        /** False for a third party claiming against someone else's policy. */
        private boolean policyHolder;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PolicyDto {
        private String policyNumber;
        private PolicyType policyType;
        private String market;
        private String currency;
        private BigDecimal coverageLimit;
        private LocalDate startDate;
        private LocalDate endDate;
        private String holderName;
        private String holderEmail;
        private String holderPhone;
    }
}
