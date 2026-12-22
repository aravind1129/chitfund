CREATE TABLE otp_code (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT       NOT NULL REFERENCES app_user(id),
    purpose      VARCHAR(20)  NOT NULL
                 CHECK (purpose IN ('REGISTER', 'RESET_PASSWORD', 'CHANGE_PHONE')),
    target_phone VARCHAR(15),
    code_hash    VARCHAR(100) NOT NULL,
    expires_at   TIMESTAMP    NOT NULL,
    attempts     INT          NOT NULL DEFAULT 0,
    used         BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP    NOT NULL DEFAULT now()
);
CREATE INDEX idx_otp_user_purpose ON otp_code (user_id, purpose);

ALTER TABLE app_user ADD COLUMN token_version INT NOT NULL DEFAULT 0;