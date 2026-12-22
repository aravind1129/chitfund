CREATE SEQUENCE receipt_seq START 1;

-- the same transaction id can't be used for two payments
CREATE UNIQUE INDEX uq_payment_utr ON payment (utr_number) WHERE utr_number IS NOT NULL;

CREATE TABLE payment_audit (
    id            BIGSERIAL PRIMARY KEY,
    payment_id    BIGINT       NOT NULL REFERENCES payment(id),
    action        VARCHAR(20)  NOT NULL,
    from_status   VARCHAR(20),
    to_status     VARCHAR(20)  NOT NULL,
    actor_user_id BIGINT       NOT NULL REFERENCES app_user(id),
    note          VARCHAR(200),
    created_at    TIMESTAMP    NOT NULL DEFAULT now()
);
CREATE INDEX idx_audit_payment ON payment_audit (payment_id);