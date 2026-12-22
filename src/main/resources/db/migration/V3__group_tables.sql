CREATE TABLE chit_group (
    id             BIGSERIAL PRIMARY KEY,
    plan_id        BIGINT       NOT NULL REFERENCES plan(id),
    name           VARCHAR(120) NOT NULL,
    start_date     DATE         NOT NULL,
    due_day        INT          NOT NULL CHECK (due_day BETWEEN 1 AND 28),
    selection_mode VARCHAR(10)  NOT NULL DEFAULT 'ADMIN'
                   CHECK (selection_mode IN ('ADMIN','INTEREST','DRAW')),
    status         VARCHAR(12)  NOT NULL DEFAULT 'ACTIVE'
                   CHECK (status IN ('ACTIVE','COMPLETED','CANCELLED'))
);

CREATE TABLE group_member (
    id       BIGSERIAL PRIMARY KEY,
    group_id BIGINT NOT NULL REFERENCES chit_group(id),
    user_id  BIGINT NOT NULL REFERENCES app_user(id),
    slot_no  INT    NOT NULL CHECK (slot_no > 0),
    UNIQUE (group_id, slot_no),
    UNIQUE (group_id, user_id)
);

CREATE TABLE group_month (
    id                     BIGSERIAL PRIMARY KEY,
    group_id               BIGINT        NOT NULL REFERENCES chit_group(id),
    month_no               INT           NOT NULL CHECK (month_no > 0),
    due_date               DATE          NOT NULL,
    payout_amount          NUMERIC(12,2) NOT NULL CHECK (payout_amount > 0),
    winner_group_member_id BIGINT REFERENCES group_member(id),
    payout_date            DATE,
    UNIQUE (group_id, month_no)
);

CREATE UNIQUE INDEX uq_one_win_per_member
    ON group_month (group_id, winner_group_member_id)
    WHERE winner_group_member_id IS NOT NULL;

CREATE TABLE payment (
    id              BIGSERIAL PRIMARY KEY,
    group_month_id  BIGINT        NOT NULL REFERENCES group_month(id),
    group_member_id BIGINT        NOT NULL REFERENCES group_member(id),
    amount_due      NUMERIC(12,2) NOT NULL CHECK (amount_due > 0),
    amount_paid     NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (amount_paid >= 0),
    status          VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                    CHECK (status IN ('PENDING','PENDING_VERIFICATION','PAID','REJECTED')),
    mode            VARCHAR(15),
    utr_number      VARCHAR(40),
    paid_on         DATE,
    receipt_no      VARCHAR(30) UNIQUE,
    UNIQUE (group_month_id, group_member_id)
);