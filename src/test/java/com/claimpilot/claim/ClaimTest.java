package com.claimpilot.claim;

import com.claimpilot.customer.Customer;
import com.claimpilot.policy.Policy;
import com.claimpilot.policy.PolicyType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClaimTest {

    private Claim claim;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("Asha", "Rao", "asha@example.com",
                "425-555-0100", LocalDate.of(1990, 5, 1));
        Policy policy = new Policy(customer, "POL-000001", PolicyType.AUTO,
                new BigDecimal("50000.00"), new BigDecimal("500.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        claim = new Claim(policy, "CLM-2026-000001", LocalDate.of(2026, 11, 20),
                "Rear-ended at a stop light", new BigDecimal("1000.00"));
    }

    // ----- Helpers -----

    /** Walks the fresh SUBMITTED claim to the given state using its real methods (the matrix ROW). */
    private void walkTo(ClaimStatus target) {
        switch (target) {
            case SUBMITTED -> { }
            case UNDER_REVIEW -> claim.startReview();
            case APPROVED -> {
                claim.startReview();
                claim.approve(new BigDecimal("500.00"));
            }
            case REJECTED -> {
                claim.startReview();
                claim.reject("Not covered");
            }
            case PAID -> {
                claim.startReview();
                claim.approve(new BigDecimal("500.00"));
                claim.markPaid();
            }
        }
    }

    /** Runs one action by name, always with valid inputs, so only the state can cause a refusal (the matrix COLUMN). */
    private void perform(String action) {
        switch (action) {
            case "startReview" -> claim.startReview();
            case "approve" -> claim.approve(new BigDecimal("500.00"));
            case "reject" -> claim.reject("Not covered");
            case "markPaid" -> claim.markPaid();
            default -> throw new IllegalArgumentException("Unknown action: " + action);
        }
    }

    // ----- Rule tests -----

    @Test
    void newClaimStartsSubmittedWithOneHistoryEntry() {
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.SUBMITTED);
        assertThat(claim.getHistory()).hasSize(1);

        ClaimStatusHistory first = claim.getHistory().get(0);
        assertThat(first.getFromStatus()).isNull();
        assertThat(first.getToStatus()).isEqualTo(ClaimStatus.SUBMITTED);
    }

    @Test
    void happyPathRecordsEveryStep() {
        claim.startReview();
        claim.approve(new BigDecimal("800.00"));
        claim.markPaid();

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.PAID);
        assertThat(claim.getApprovedAmount()).isEqualByComparingTo("800.00");
        assertThat(claim.getHistory())
                .extracting(ClaimStatusHistory::getToStatus)
                .containsExactly(ClaimStatus.SUBMITTED, ClaimStatus.UNDER_REVIEW,
                        ClaimStatus.APPROVED, ClaimStatus.PAID);
    }

    @Test
    void approveAboveClaimedAmountThrowsIllegalArgument() {
        walkTo(ClaimStatus.UNDER_REVIEW);

        assertThatThrownBy(() -> claim.approve(new BigDecimal("1000.01")))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.UNDER_REVIEW);
    }

    @Test
    void rejectWithBlankReasonThrowsIllegalArgument() {
        walkTo(ClaimStatus.UNDER_REVIEW);

        assertThatThrownBy(() -> claim.reject("   "))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.UNDER_REVIEW);
    }

    @Test
    void historyIsReadOnlyFromOutside() {
        assertThatThrownBy(() -> claim.getHistory().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @ParameterizedTest
    @EnumSource(ClaimStatus.class)
    void walkToReachesEveryState(ClaimStatus state) {
        walkTo(state);
        assertThat(claim.getStatus()).isEqualTo(state);
    }

    // ----- Transition matrix: every state × every action -----

    @ParameterizedTest(name = "{0} --{1}--> {2}")
    @CsvSource({
            "SUBMITTED,    startReview, UNDER_REVIEW",
            "UNDER_REVIEW, approve,     APPROVED",
            "UNDER_REVIEW, reject,      REJECTED",
            "APPROVED,     markPaid,    PAID"
    })
    void allowedTransitions(ClaimStatus from, String action, ClaimStatus expected) {
        walkTo(from);
        perform(action);
        assertThat(claim.getStatus()).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0} --{1}--> refused")
    @CsvSource({
            "SUBMITTED,    approve",
            "SUBMITTED,    reject",
            "SUBMITTED,    markPaid",
            "UNDER_REVIEW, startReview",
            "UNDER_REVIEW, markPaid",
            "APPROVED,     startReview",
            "APPROVED,     approve",
            "APPROVED,     reject",
            "REJECTED,     startReview",
            "REJECTED,     approve",
            "REJECTED,     reject",
            "REJECTED,     markPaid",
            "PAID,         startReview",
            "PAID,         approve",
            "PAID,         reject",
            "PAID,         markPaid"
    })
    void forbiddenTransitions(ClaimStatus from, String action) {
        walkTo(from);

        assertThatThrownBy(() -> perform(action))
                .isInstanceOf(IllegalStateException.class);
        assertThat(claim.getStatus()).isEqualTo(from);
    }
}