-- ============================================================
-- Seed Data: Inserted once at application startup for demo purposes
-- H2's MERGE INTO prevents duplicate inserts on restart
-- ============================================================

-- Insert sample budgets (monthly spending limits per category)
MERGE INTO budget (id, category, monthly_limit, created_at)
KEY (id) VALUES
(1, 'FOOD',        5000.00, CURRENT_TIMESTAMP),
(2, 'TRANSPORT',   2000.00, CURRENT_TIMESTAMP),
(3, 'SHOPPING',    3000.00, CURRENT_TIMESTAMP),
(4, 'UTILITIES',   1500.00, CURRENT_TIMESTAMP),
(5, 'HEALTHCARE',  2000.00, CURRENT_TIMESTAMP);

-- Insert sample transactions for the current month
MERGE INTO transaction (id, title, amount, type, category, note, transaction_date)
KEY (id) VALUES
(1,  'Monthly Salary',        85000.00, 'INCOME',  'SALARY',    'Base salary',          DATEADD('DAY', -25, CURRENT_DATE)),
(2,  'Grocery Shopping',       1200.00, 'EXPENSE', 'FOOD',      'Weekly groceries',     DATEADD('DAY', -20, CURRENT_DATE)),
(3,  'Electricity Bill',        850.00, 'EXPENSE', 'UTILITIES', 'Monthly electricity',  DATEADD('DAY', -18, CURRENT_DATE)),
(4,  'Uber Rides',              600.00, 'EXPENSE', 'TRANSPORT', 'Office commute',       DATEADD('DAY', -15, CURRENT_DATE)),
(5,  'Freelance Project',     12000.00, 'INCOME',  'FREELANCE', 'Web design project',   DATEADD('DAY', -12, CURRENT_DATE)),
(6,  'Restaurant Dinner',       900.00, 'EXPENSE', 'FOOD',      'Team dinner',          DATEADD('DAY', -10, CURRENT_DATE)),
(7,  'Amazon Shopping',        2200.00, 'EXPENSE', 'SHOPPING',  'Electronics',          DATEADD('DAY',  -8, CURRENT_DATE)),
(8,  'Doctor Visit',            500.00, 'EXPENSE', 'HEALTHCARE','General checkup',      DATEADD('DAY',  -5, CURRENT_DATE)),
(9,  'Petrol Refill',           400.00, 'EXPENSE', 'TRANSPORT', 'Car fuel',             DATEADD('DAY',  -3, CURRENT_DATE)),
(10, 'Dividend Income',        3000.00, 'INCOME',  'INVESTMENT','Stock dividends',      DATEADD('DAY',  -1, CURRENT_DATE));
