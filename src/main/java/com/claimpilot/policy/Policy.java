package com.claimpilot.policy;

import com.claimpilot.customer.Customer;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "policies")
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "policy_number", nullable = false, length = 20, updatable = false)
    private String policyNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private PolicyType type;

    @Column(name = "coverage_limit", nullable = false, precision = 12, scale = 2)
    private BigDecimal coverageLimit;

    @Column(name = "deductible", nullable = false, precision = 12, scale = 2)
    private BigDecimal deductible;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PolicyStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)   // updatable: it must change on every update
    private Instant updatedAt;

    // For Hibernate only: it creates an empty object, then fills the fields from the row
    protected Policy() {
    }

    public Policy(Customer customer, String policyNumber, PolicyType type, BigDecimal coverageLimit,
                  BigDecimal deductible, LocalDate startDate, LocalDate endDate) {

        // ----- Guard clauses: reject invalid values before storing anything -----
        if (coverageLimit.signum() <= 0) {
            throw new IllegalArgumentException("Coverage limit must be greater than 0");
        }
        if (deductible.signum() < 0) {
            throw new IllegalArgumentException("Deductible can't be negative");
        }
        if (deductible.compareTo(coverageLimit) >= 0) {
            throw new IllegalArgumentException("Deductible must be less than the coverage limit");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after the start date");
        }

        this.customer = customer;
        this.policyNumber = policyNumber;
        this.type = type;
        this.coverageLimit = coverageLimit;
        this.deductible = deductible;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = PolicyStatus.ACTIVE;   // every new policy starts active
    }

    // ----- State changes: only an ACTIVE policy can be cancelled or expired -----

    public void cancel() {
        if (status != PolicyStatus.ACTIVE) {
            throw new IllegalStateException("Only active policies can be cancelled");
        }
        this.status = PolicyStatus.CANCELLED;
    }

    public void expire() {
        if (status != PolicyStatus.ACTIVE) {
            throw new IllegalStateException("Only active policies can be expired");
        }
        this.status = PolicyStatus.EXPIRED;
    }

    // ----- Getters (JavaBeans naming: getX) -----

    public UUID getId() { return id; }
    public Customer getCustomer() { return customer; }
    public String getPolicyNumber() { return policyNumber; }
    public PolicyType getType() { return type; }
    public BigDecimal getCoverageLimit() { return coverageLimit; }
    public BigDecimal getDeductible() { return deductible; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public PolicyStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}