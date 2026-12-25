package com.protectyou.claimsworkbench.respository;

import java.math.BigDecimal;

/** One row of the workload summary query. */
public interface OutstandingByCurrency {
    String getCurrency();

    long getClaimCount();

    long getOverdueCount();

    BigDecimal getOutstandingAmount();
}
