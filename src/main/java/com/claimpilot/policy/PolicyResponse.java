package com.claimpilot.policy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PolicyResponse(
    UUID id,
    UUID customerId,
    String policyNumber,
    PolicyType type,
    BigDecimal coverageLimit,
    BigDecimal deductible,
    LocalDate startDate,
    LocalDate endDate,
    PolicyStatus status,
    Instant createdAt,
    Instant updatedAt
) {}


