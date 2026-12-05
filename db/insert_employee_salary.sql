-- insert_employee_salary.sql : two months of past disbursements for history
INSERT INTO employee_salary (employee_id, payment_date, amount, description) VALUES
    (3, '2026-10-31', 180000.00, 'Salary for October 2026'),
    (4, '2026-10-31', 150000.00, 'Salary for October 2026'),
    (5, '2026-10-31', 120000.00, 'Salary for October 2026'),
    (6, '2026-10-31', 175000.00, 'Salary for October 2026'),
    (7, '2026-10-31', 115000.00, 'Salary for October 2026'),
    (8, '2026-10-31', 145000.00, 'Salary for October 2026'),
    (9, '2026-10-31', 110000.00, 'Salary for October 2026'),
    (3, '2026-11-30', 180000.00, 'Salary for November 2026'),
    (4, '2026-11-30', 150000.00, 'Salary for November 2026'),
    (5, '2026-11-30', 120000.00, 'Salary for November 2026'),
    (6, '2026-11-30', 175000.00, 'Salary for November 2026');
-- Employees 7, 8, 9 are still unpaid for November: a natural "disburse selected" demo.
