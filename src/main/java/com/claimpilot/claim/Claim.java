package com.claimpilot.claim;

import com.claimpilot.policy.Policy;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @Column(name = "claim_number", nullable = false, length = 20, updatable = false)
    private String claimNumber;

    @Column(name = "incident_date", nullable = false, updatable = false)
    private LocalDate incidentDate;

    @Column(name = "description", nullable = false, length = 2000, updatable = false)
    private String description;

    @Column(name = "claimed_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal claimedAmount;

    @Column(name = "approved_amount", precision = 12, scale = 2)
    private BigDecimal approvedAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ClaimStatus status;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;

    @CreationTimestamp
    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "claim", cascade = CascadeType.ALL)
    @OrderBy("changedAt ASC")
    private List<ClaimStatusHistory> history = new ArrayList<>();

    protected Claim() {
        // Required by JPA
    }

    public Claim(Policy policy, String claimNumber, LocalDate incidentDate, String description,
                 BigDecimal claimedAmount) {
        this.policy = policy;
        this.claimNumber = claimNumber;
        this.incidentDate = incidentDate;
        this.description = description;
        this.claimedAmount = claimedAmount;
        changeStatus(ClaimStatus.SUBMITTED, "Claim submitted");   // first history entry: (none) → SUBMITTED
    }

    // ---------- Business methods: the only ways a claim's status can change ----------

    public void startReview() {
        if (status != ClaimStatus.SUBMITTED) {
            throw new IllegalStateException("Only submitted claims can be put under review");
        }
        changeStatus(ClaimStatus.UNDER_REVIEW, "Review started");
    }

    public void approve(BigDecimal amount) {
        if (status != ClaimStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Only claims under review can be approved");
        }
        if (amount.compareTo(claimedAmount) > 0) {
            throw new IllegalArgumentException("Approved amount can't exceed the claimed amount");
        }
        this.approvedAmount = amount;
        changeStatus(ClaimStatus.APPROVED, "Approved for " + amount);
    }

    public void reject(String reason) {
        if (status != ClaimStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Only claims under review can be rejected");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A rejection reason is required");
        }
        this.rejectionReason = reason;
        changeStatus(ClaimStatus.REJECTED, reason);
    }

    public void markPaid() {
        if (status != ClaimStatus.APPROVED) {
            throw new IllegalStateException("Only approved claims can be paid");
        }
        changeStatus(ClaimStatus.PAID, "Payment sent");
    }

    private void changeStatus(ClaimStatus newStatus, String note) {
        history.add(new ClaimStatusHistory(this, this.status, newStatus, note));
        this.status = newStatus;
    }

    // ---------- Getters ----------

    public UUID getId() { return id; }
    public Policy getPolicy() { return policy; }
    public String getClaimNumber() { return claimNumber; }
    public LocalDate getIncidentDate() { return incidentDate; }
    public String getDescription() { return description; }
    public BigDecimal getClaimedAmount() { return claimedAmount; }
    public BigDecimal getApprovedAmount() { return approvedAmount; }
    public ClaimStatus getStatus() { return status; }
    public String getRejectionReason() { return rejectionReason; }
    public Instant getSubmittedAt() { return submittedAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public List<ClaimStatusHistory> getHistory() {
        return Collections.unmodifiableList(history);
    }
}