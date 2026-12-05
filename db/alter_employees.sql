-- alter_employees.sql
-- The ERP diagram has no column for an employee's current monthly salary, which
-- use case 6.4 ("modify salary details") needs, so it is added here.
ALTER TABLE employees
    ADD COLUMN salary DECIMAL(12, 2) NOT NULL DEFAULT 0.00 AFTER title;

ALTER TABLE employees
    ADD CONSTRAINT uq_employees_email UNIQUE (email),
    ADD CONSTRAINT chk_employees_salary CHECK (salary >= 0),
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department) REFERENCES departments (department_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;
