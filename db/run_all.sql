-- run_all.sql : run from this folder with  mysql -u root -p < run_all.sql
DROP DATABASE IF EXISTS academic_erp;
CREATE DATABASE academic_erp;
USE academic_erp;
SOURCE create_departments.sql;
SOURCE create_employees.sql;
SOURCE create_employee_salary.sql;
SOURCE alter_departments.sql;
SOURCE alter_employees.sql;
SOURCE alter_employee_salary.sql;
SOURCE insert_departments.sql;
SOURCE insert_employees.sql;
SOURCE insert_employee_salary.sql;
