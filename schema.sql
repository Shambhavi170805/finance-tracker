-- Create database (run separately if you prefer)
CREATE DATABASE IF NOT EXISTS financetracker;
USE financetracker;

CREATE TABLE IF NOT EXISTS transactions (
  id INT AUTO_INCREMENT PRIMARY KEY,
  date DATE NOT NULL,
  category VARCHAR(100) NOT NULL,
  amount DOUBLE NOT NULL,
  description VARCHAR(255)
);

-- Example row:
-- INSERT INTO transactions (date, category, amount, description) VALUES ('2026-03-12', 'Food', -250.00, 'Dinner');
