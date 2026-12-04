CREATE SEQUENCE claim_number_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE claims (
                        id                UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
                        policy_id         UUID          NOT NULL,
                        claim_number      VARCHAR(20)   NOT NULL,
                        incident_date     DATE          NOT NULL,
                        description       VARCHAR(2000) NOT NULL,
                        claimed_amount    NUMERIC(12,2) NOT NULL,
                        approved_amount   NUMERIC(12,2),
                        status            VARCHAR(20)   NOT NULL,
                        rejection_reason  VARCHAR(1000),
                        submitted_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
                        updated_at        TIMESTAMPTZ   NOT NULL DEFAULT now(),

                        CONSTRAINT fk_claims_policy FOREIGN KEY (policy_id) REFERENCES policies (id),
                        CONSTRAINT uk_claims_claim_number UNIQUE (claim_number),
                        CONSTRAINT ck_claims_status CHECK (status IN ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'PAID')),
                        CONSTRAINT ck_claims_claimed_amount CHECK (claimed_amount > 0),
                        CONSTRAINT ck_claims_approved_amount
                            CHECK (approved_amount IS NULL OR (approved_amount > 0 AND approved_amount <= claimed_amount)),
                        CONSTRAINT ck_claims_approved_has_amount
                            CHECK (status NOT IN ('APPROVED', 'PAID') OR approved_amount IS NOT NULL),
                        CONSTRAINT ck_claims_rejected_has_reason
                            CHECK (status <> 'REJECTED' OR rejection_reason IS NOT NULL)
);

CREATE INDEX idx_claims_policy_id ON claims (policy_id);
CREATE INDEX idx_claims_status    ON claims (status);