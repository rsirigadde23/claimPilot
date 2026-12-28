package com.claimpilot.policy;

import com.claimpilot.customer.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PolicyTest {

    private Customer customer;   // fields: fresh for every test
    private Policy policy;

    @BeforeEach
    void setUp() {
        customer = new Customer("Asha", "Rao", "asha@example.com",
                "425-555-0100", LocalDate.of(1990, 5, 1));
        policy = newPolicy(new BigDecimal("50000.00"), new BigDecimal("500.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
    }

    // ----- Helpers -----

    /** Builds a policy where only the 4 values with business rules can vary. */
    private Policy newPolicy(BigDecimal coverageLimit, BigDecimal deductible,
                             LocalDate startDate, LocalDate endDate) {
        return new Policy(customer, "POL-000001", PolicyType.AUTO,
                coverageLimit, deductible, startDate, endDate);
    }

    /** Moves the fresh ACTIVE policy into the given state (the matrix ROW). */
    private void walkTo(PolicyStatus target) {
        switch (target) {
            case ACTIVE -> { }                    // already there
            case CANCELLED -> policy.cancel();
            case EXPIRED -> policy.expire();
        }
    }

    /** Runs one action by name (the matrix COLUMN). */
    private void perform(String action) {
        switch (action) {
            case "cancel" -> policy.cancel();
            case "expire" -> policy.expire();
            default -> throw new IllegalArgumentException("Unknown action: " + action);
        }
    }

    // ----- Rule tests: the constructor guards -----

    @Test
    void newPolicyStartsActive() {
        assertThat(policy.getStatus()).isEqualTo(PolicyStatus.ACTIVE);
    }

    @Test
    void zeroCoverageLimitIsRejected() {
        assertThatThrownBy(() -> newPolicy(BigDecimal.ZERO, BigDecimal.ZERO,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Coverage limit must be greater than 0");
    }

    @Test
    void negativeDeductibleIsRejected() {
        assertThatThrownBy(() -> newPolicy(new BigDecimal("1000"), new BigDecimal("-1"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Deductible can't be negative");
    }

    @Test
    void deductibleEqualToCoverageIsRejected() {
        assertThatThrownBy(() -> newPolicy(new BigDecimal("1000"), new BigDecimal("1000"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Deductible must be less than the coverage limit");
    }

    @Test
    void endDateEqualToStartDateIsRejected() {
        assertThatThrownBy(() -> newPolicy(new BigDecimal("1000"), new BigDecimal("100"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("End date must be after the start date");
    }

    // ----- Checking the helper itself -----

    @ParameterizedTest
    @EnumSource(PolicyStatus.class)   // runs once per status: ACTIVE, CANCELLED, EXPIRED
    void walkToReachesEveryState(PolicyStatus state) {
        walkTo(state);
        assertThat(policy.getStatus()).isEqualTo(state);
    }

    // ----- Transition matrix: 3 states × 2 actions = 2 allowed + 4 forbidden -----

    @ParameterizedTest(name = "{0} --{1}--> {2}")
    @CsvSource({
            "ACTIVE, cancel, CANCELLED",
            "ACTIVE, expire, EXPIRED"
    })
    void allowedTransitions(PolicyStatus from, String action, PolicyStatus expected) {
        walkTo(from);
        perform(action);
        assertThat(policy.getStatus()).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0} --{1}--> refused")
    @CsvSource({
            "CANCELLED, cancel",
            "CANCELLED, expire",
            "EXPIRED,   cancel",
            "EXPIRED,   expire"
    })
    void forbiddenTransitions(PolicyStatus from, String action) {
        walkTo(from);

        assertThatThrownBy(() -> perform(action))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only active policies");
        assertThat(policy.getStatus()).isEqualTo(from);   // refused means unchanged
    }
}