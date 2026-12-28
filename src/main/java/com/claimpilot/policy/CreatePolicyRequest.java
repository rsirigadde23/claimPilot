package com.claimpilot.policy;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreatePolicyRequest(
        @NotNull(message = "Type is required")
        PolicyType type,

        @NotNull(message = "Coverage limit is required")
        @Positive(message = "Coverage limit must be greater than 0")
        @Digits(integer = 10, fraction = 2,
                message = "Coverage limit can have at most {integer} digits and {fraction} decimals")
        BigDecimal coverageLimit,

        @NotNull(message = "Deductible is required")
        @PositiveOrZero(message = "Deductible can't be negative")
        @Digits(integer = 10, fraction = 2,
                message = "Deductible can have at most {integer} digits and {fraction} decimals")
        BigDecimal deductible,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate
) {
}
