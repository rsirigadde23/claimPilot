CREATE TABLE claim_documents (
                                 id             UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
                                 claim_id       UUID         NOT NULL,
                                 file_name      VARCHAR(255) NOT NULL,
                                 document_type  VARCHAR(30)  NOT NULL,
                                 content_type   VARCHAR(100) NOT NULL,
                                 size_bytes     BIGINT       NOT NULL,
                                 uploaded_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),

                                 CONSTRAINT fk_claim_documents_claim FOREIGN KEY (claim_id) REFERENCES claims (id) ON DELETE CASCADE,
                                 CONSTRAINT ck_claim_documents_type
                                     CHECK (document_type IN ('MEDICAL_BILL', 'REPAIR_INVOICE', 'PHOTO', 'POLICE_REPORT', 'OTHER')),
                                 CONSTRAINT ck_claim_documents_size CHECK (size_bytes > 0)
);

CREATE INDEX idx_claim_documents_claim_id ON claim_documents (claim_id);