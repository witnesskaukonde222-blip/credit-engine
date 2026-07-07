package com.creditengine.domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Guards every loan status transition through a single, testable table.
 * Nothing in the codebase should write `if (status == ACTIVE)` to decide
 * whether a transition is legal — it asks this class instead.
 */
public final class LoanStateMachine {

    private static final Map<LoanStatus, Set<LoanStatus>> TRANSITIONS = new EnumMap<>(LoanStatus.class);

    static {
        TRANSITIONS.put(LoanStatus.PENDING, EnumSet.of(
                LoanStatus.APPROVED, LoanStatus.DECLINED, LoanStatus.REFERRED, LoanStatus.CANCELLED));
        TRANSITIONS.put(LoanStatus.REFERRED, EnumSet.of(
                LoanStatus.APPROVED, LoanStatus.DECLINED, LoanStatus.CANCELLED));
        TRANSITIONS.put(LoanStatus.APPROVED, EnumSet.of(
                LoanStatus.DISBURSED, LoanStatus.CANCELLED));
        TRANSITIONS.put(LoanStatus.DISBURSED, EnumSet.of(LoanStatus.ACTIVE));
        TRANSITIONS.put(LoanStatus.ACTIVE, EnumSet.of(
                LoanStatus.REPAID, LoanStatus.DEFAULTED));
        TRANSITIONS.put(LoanStatus.DEFAULTED, EnumSet.of(LoanStatus.WRITTEN_OFF));
        TRANSITIONS.put(LoanStatus.REPAID, EnumSet.noneOf(LoanStatus.class));
        TRANSITIONS.put(LoanStatus.WRITTEN_OFF, EnumSet.noneOf(LoanStatus.class));
        TRANSITIONS.put(LoanStatus.DECLINED, EnumSet.noneOf(LoanStatus.class));
        TRANSITIONS.put(LoanStatus.CANCELLED, EnumSet.noneOf(LoanStatus.class));
    }

    private LoanStateMachine() {
    }

    public static boolean canTransition(LoanStatus from, LoanStatus to) {
        return TRANSITIONS.getOrDefault(from, EnumSet.noneOf(LoanStatus.class)).contains(to);
    }

    public static void assertTransition(LoanStatus from, LoanStatus to) {
        if (!canTransition(from, to)) {
            throw new IllegalStateException(
                    "Illegal loan transition: " + from + " -> " + to);
        }
    }
}
