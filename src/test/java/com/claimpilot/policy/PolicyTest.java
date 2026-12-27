package com.claimpilot.policy;

import com.claimpilot.claim.Claim;
import com.claimpilot.claim.ClaimStatus;
import com.claimpilot.claim.ClaimStatusHistory;
import com.claimpilot.customer.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class PolicyTest {

    private Customer customer;
    private Policy policy;
    @BeforeEach
    void setUp() {
        Customer customer = new Customer("Asha", "Rao", "asha@example.com",
                "425-555-0100", LocalDate.of(1990, 5, 1));

         policy = newPolicy(new BigDecimal("50000.00"),new BigDecimal("500.00"),
                LocalDate.of(2026,1,1),LocalDate.of(2026,12,31));

            }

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
    void negativeDeductibleIsRejected(){
        assertThatThrownBy(() -> newPolicy(new BigDecimal("1000"), new BigDecimal("-1"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Deductible can't be negative");
    }

    @Test
    void deductibleEqualToCoverageIsRejected(){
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
    // ----- Helpers -----
    private Policy newPolicy(BigDecimal coverageLimit, BigDecimal deductible,
                             LocalDate startDate, LocalDate endDate) {
        return new Policy(customer, "POL-000001", PolicyType.AUTO,
                coverageLimit, deductible, startDate, endDate);
    }
}
