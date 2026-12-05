-- Use case 6.4 Faculty Disburse Salary
-- create_departments.sql : departments of the university (Accounts, CSE, ECE, ...)
CREATE TABLE IF NOT EXISTS departments (
    department_id INT          NOT NULL AUTO_INCREMENT,
    name          VARCHAR(50)  NOT NULL,
    capacity      INT          NOT NULL,
    PRIMARY KEY (department_id)
) ENGINE = InnoDB;
