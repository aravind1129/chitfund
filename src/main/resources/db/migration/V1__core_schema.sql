CREATE TABLE app_user (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(120) NOT NULL,
    phone         VARCHAR(15)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL CHECK (role IN ('ADMIN', 'MEMBER')),
    active        BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE plan (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(80)   NOT NULL,
    pot_amount      NUMERIC(12,2) NOT NULL CHECK (pot_amount > 0),
    members_count   INT           NOT NULL CHECK (members_count > 0),
    duration_months INT           NOT NULL CHECK (duration_months > 0),
    monthly_due     NUMERIC(12,2) NOT NULL CHECK (monthly_due > 0)
);

CREATE TABLE plan_payout_schedule (
    plan_id       BIGINT        NOT NULL REFERENCES plan(id),
    month_no      INT           NOT NULL CHECK (month_no > 0),
    payout_amount NUMERIC(12,2) NOT NULL CHECK (payout_amount > 0),
    PRIMARY KEY (plan_id, month_no)
);