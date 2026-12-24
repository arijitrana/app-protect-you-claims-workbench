package com.protectyou.claimsworkbench.enums;

import java.util.EnumSet;
import java.util.Set;

public enum ClaimStatus {
    NEW,
    UNDER_REVIEW,
    AWAITING_INFO,
    APPROVED,
    REJECTED,
    SETTLED,
    CLOSED;

    /**
     * Claims that still need work and still carry outstanding liability.
     */
    public static final Set<ClaimStatus> OPEN = Set.copyOf(EnumSet.of(
            NEW,
            UNDER_REVIEW,
            AWAITING_INFO,
            APPROVED
    ));

    public boolean isOpen() {
        return OPEN.contains(this);
    }
}
