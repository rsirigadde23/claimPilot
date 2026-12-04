CREATE SEQUENCE policy_number_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE policies (
                          id              UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
                          customer_id     UUID          NOT NULL,
                          policy_number   VARCHAR(20)   NOT NULL,
                          type            VARCHAR(20)   NOT NULL,
                          coverage_limit  NUMERIC(12,2) NOT NULL,
                          deductible      NUMERIC(12,2) NOT NULL DEFAULT 0,
                          start_date      DATE          NOT NULL,
                          end_date        DATE          NOT NULL,
                          status          VARCHAR(20)   NOT NULL,
                          created_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
                          updated_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),

                          CONSTRAINT fk_policies_customer FOREIGN KEY (customer_id) REFERENCES customers (id),
                          CONSTRAINT uk_policies_policy_number UNIQUE (policy_number),
                          CONSTRAINT ck_policies_type   CHECK (type IN ('AUTO', 'HEALTH', 'HOME')),
                          CONSTRAINT ck_policies_status CHECK (status IN ('ACTIVE', 'CANCELLED', 'EXPIRED')),
                          CONSTRAINT ck_policies_coverage_limit CHECK (coverage_limit > 0),
                          CONSTRAINT ck_policies_deductible CHECK (deductible >= 0 AND deductible < coverage_limit),
                          CONSTRAINT ck_policies_dates CHECK (end_date > start_date)
);

CREATE INDEX idx_policies_customer_id ON policies (customer_id);