-- alter_employee_salary.sql
-- pay_month lets the database itself refuse a second salary for the same employee in the same month.
ALTER TABLE employee_salary
    ADD COLUMN pay_month CHAR(7) AS (DATE_FORMAT(payment_date, '%Y-%m')) STORED;

ALTER TABLE employee_salary
    ADD CONSTRAINT chk_employee_salary_amount CHECK (amount > 0),
    ADD CONSTRAINT uq_employee_salary_month UNIQUE (employee_id, pay_month),
    ADD CONSTRAINT fk_employee_salary_employee
        FOREIGN KEY (employee_id) REFERENCES employees (employee_id)
        ON UPDATE CASCADE ON DELETE CASCADE;

CREATE INDEX idx_employee_salary_date ON employee_salary (payment_date);
