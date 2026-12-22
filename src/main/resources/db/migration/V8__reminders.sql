ALTER TABLE payment ADD COLUMN reminders_enabled BOOLEAN NOT NULL DEFAULT TRUE;

CREATE TABLE reminder_log (
    id         BIGSERIAL PRIMARY KEY,
    payment_id BIGINT       NOT NULL REFERENCES payment(id),
    channel    VARCHAR(10)  NOT NULL DEFAULT 'SMS',
    status     VARCHAR(10)  NOT NULL CHECK (status IN ('QUEUED', 'SENT', 'FAILED')),
    message    VARCHAR(300) NOT NULL,
    error      VARCHAR(200),
    sent_at    TIMESTAMP    NOT NULL
);
CREATE INDEX idx_reminder_payment_sent ON reminder_log (payment_id, sent_at);