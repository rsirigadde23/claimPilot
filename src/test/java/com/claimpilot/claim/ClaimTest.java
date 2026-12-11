package com.claimpilot.claim;

import com.claimpilot.customer.Customer;
import com.claimpilot.policy.Policy;
import com.claimpilot.policy.PolicyType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
    void approveBeforeReviewThrowsIllegalState() {
        assertThatThrownBy(() -> claim.approve(new BigDecimal("800.00")))
                .isInstanceOf(IllegalStateException.class);

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.SUBMITTED);
    }

    @Test
    void approveAboveClaimedAmountThrowsIllegalArgument() {
        claim.startReview();

        assertThatThrownBy(() -> claim.approve(new BigDecimal("1000.01")))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.UNDER_REVIEW);
    }

    @Test
    void rejectWithBlankReasonThrowsIllegalArgument() {
        claim.startReview();

        assertThatThrownBy(() -> claim.reject("   "))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.UNDER_REVIEW);
    }

    @Test
    void historyIsReadOnlyFromOutside() {
        assertThatThrownBy(() -> claim.getHistory().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void approvedClaimCannotBeApprovedAgain(){
        //Arrange: walk the claim to get approved
        claim.startReview();
        claim.approve(new BigDecimal("500.00"));

        //act + assert: approving again must be refused
        assertThatThrownBy(()-> claim.approve(new BigDecimal("500.00"))).isInstanceOf(IllegalStateException.class);
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.APPROVED);
    }
    @Test
    void paidClaimCannotStartReview(){
    claim.startReview();
    claim.approve(new BigDecimal("500.00"));
    claim.markPaid();

        // Act + Assert: startReview() must be refused
        assertThatThrownBy(() -> claim.startReview())
                .isInstanceOf(IllegalStateException.class);

        // Assert: nothing changed
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.PAID);
    }

    @Test
    void rejectedClaimCannotBeMarkPaid(){
        claim.startReview();
        claim.reject("Not covered");

        assertThatThrownBy(()-> claim.markPaid()).isInstanceOf(IllegalStateException.class);

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.REJECTED);

    }

}