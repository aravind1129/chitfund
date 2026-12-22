INSERT INTO plan (name, pot_amount, members_count, duration_months, monthly_due)
VALUES ('1 Lakh Plan', 100000.00, 20, 20, 5000.00);

INSERT INTO plan_payout_schedule (plan_id, month_no, payout_amount)
SELECT p.id,
       m,
       ROUND(82000 + (m - 1) * (36000.0 / 19), 2)
FROM plan p, generate_series(1, 20) AS m
WHERE p.name = '1 Lakh Plan';