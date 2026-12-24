package com.protectyou.claimsworkbench.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkloadSummaryDto {
    private long openClaims;
    private long overdueClaims;
    /** One total per currency. They are never added together, because there are no exchange rates. */
    private List<OutstandingDto> outstanding;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OutstandingDto {
        private String currency;
        private BigDecimal amount;
    }
}
