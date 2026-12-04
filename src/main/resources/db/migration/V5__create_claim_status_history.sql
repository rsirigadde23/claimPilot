CREATE TABLE claim_status_history (
                                      id           UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
                                      claim_id     UUID          NOT NULL,
                                      from_status  VARCHAR(20),
                                      to_status    VARCHAR(20)   NOT NULL,
                                      note         VARCHAR(1000),
                                      changed_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),

                                      CONSTRAINT fk_claim_status_history_claim FOREIGN KEY (claim_id) REFERENCES claims (id) ON DELETE CASCADE
);

CREATE INDEX idx_claim_status_history_claim_id ON claim_status_history (claim_id, changed_at);