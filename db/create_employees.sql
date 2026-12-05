-- create_employees.sql : all employees; faculty are employees whose title is a faculty title
CREATE TABLE IF NOT EXISTS employees (
    employee_id     INT           NOT NULL AUTO_INCREMENT,
    first_name      VARCHAR(50)   NOT NULL,
    last_name       VARCHAR(50),
    email           VARCHAR(100)  NOT NULL,
    title           VARCHAR(50)   NOT NULL,
    photograph_path VARCHAR(255),
    department      INT           NOT NULL,
    PRIMARY KEY (employee_id)
) ENGINE = InnoDB;
