CREATE INDEX idx_group_member_user   ON group_member (user_id);
CREATE INDEX idx_payment_member      ON payment (group_member_id);
CREATE INDEX idx_group_month_due     ON group_month (group_id, due_date);