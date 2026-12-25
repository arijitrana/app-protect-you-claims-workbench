package com.protectyou.claimsworkbench.enums;

import java.util.EnumSet;
import java.util.List;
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

    /**
     * The statuses a claim can move to from this one. A rejected claim can be reviewed again after an appeal.
     */
    public List<ClaimStatus> nextStatuses() {
        return switch (this) {
            case NEW, AWAITING_INFO -> List.of(UNDER_REVIEW);
            case UNDER_REVIEW -> List.of(AWAITING_INFO, APPROVED, REJECTED);
            case APPROVED -> List.of(SETTLED);
            case REJECTED -> List.of(UNDER_REVIEW, CLOSED);
            case SETTLED -> List.of(CLOSED);
            case CLOSED -> List.of();
        };
    }

    public boolean isOpen() {
        return OPEN.contains(this);
    }
}
