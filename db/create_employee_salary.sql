-- create_employee_salary.sql : one row per salary disbursement
CREATE TABLE IF NOT EXISTS employee_salary (
    id           INT            NOT NULL AUTO_INCREMENT,
    employee_id  INT            NOT NULL,
    payment_date DATE           NOT NULL,
    amount       DECIMAL(12, 2) NOT NULL,
    description  VARCHAR(255),
    PRIMARY KEY (id)
) ENGINE = InnoDB;
