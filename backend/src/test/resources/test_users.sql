-- Test-only: fixed login emails so the tests don't depend on the real demo Gmail accounts in insert_employees.sql.
UPDATE employees SET email = 'accounts.admin.demo@gmail.com' WHERE employee_id = 1;
UPDATE employees SET email = 'faculty.user.demo@gmail.com' WHERE employee_id = 3;
