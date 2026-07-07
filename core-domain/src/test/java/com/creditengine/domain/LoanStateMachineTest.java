package com.creditengine.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanStateMachineTest {

    @Test
    void pendingCanMoveToApprovedDeclinedReferredOrCancelled() {
        assertThat(LoanStateMachine.canTransition(LoanStatus.PENDING, LoanStatus.APPROVED)).isTrue();
        assertThat(LoanStateMachine.canTransition(LoanStatus.PENDING, LoanStatus.DECLINED)).isTrue();
        assertThat(LoanStateMachine.canTransition(LoanStatus.PENDING, LoanStatus.REFERRED)).isTrue();
        assertThat(LoanStateMachine.canTransition(LoanStatus.PENDING, LoanStatus.CANCELLED)).isTrue();
    }

    @Test
    void pendingCannotJumpStraightToDisbursed() {
        assertThat(LoanStateMachine.canTransition(LoanStatus.PENDING, LoanStatus.DISBURSED)).isFalse();
    }

    @Test
    void terminalStatesHaveNoOutboundTransitions() {
        assertThat(LoanStateMachine.canTransition(LoanStatus.REPAID, LoanStatus.ACTIVE)).isFalse();
        assertThat(LoanStateMachine.canTransition(LoanStatus.DECLINED, LoanStatus.APPROVED)).isFalse();
        assertThat(LoanStateMachine.canTransition(LoanStatus.WRITTEN_OFF, LoanStatus.ACTIVE)).isFalse();
    }

    @Test
    void activeOnlyMovesToRepaidOrDefaulted() {
        assertThat(LoanStateMachine.canTransition(LoanStatus.ACTIVE, LoanStatus.REPAID)).isTrue();
        assertThat(LoanStateMachine.canTransition(LoanStatus.ACTIVE, LoanStatus.DEFAULTED)).isTrue();
        assertThat(LoanStateMachine.canTransition(LoanStatus.ACTIVE, LoanStatus.DISBURSED)).isFalse();
    }

    @Test
    void assertTransitionThrowsOnIllegalMove() {
        assertThatThrownBy(() -> LoanStateMachine.assertTransition(LoanStatus.REPAID, LoanStatus.ACTIVE))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("REPAID -> ACTIVE");
    }

    @Test
    void assertTransitionPassesSilentlyOnLegalMove() {
        LoanStateMachine.assertTransition(LoanStatus.APPROVED, LoanStatus.DISBURSED);
    }
}
