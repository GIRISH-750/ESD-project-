-- insert_employees.sql
-- Demo Google accounts (deliverable 1d: separate emails per role):
--   employee 1 (Accounts department) -> Admin role
--   employee 5 (Assistant Professor)  -> Normal User role
INSERT INTO employees (employee_id, first_name, last_name, email, title, salary, photograph_path, department) VALUES
    (1,  'Asha',    'Rao',      'girishpheonix2004@gmail.com',   'Accounts Officer',    90000.00,  NULL, 1),
    (2,  'Vikram',  'Shetty',   'vikram.shetty@erp.example.edu', 'Accounts Assistant',  55000.00,  NULL, 1),
    (3,  'Meera',   'Iyer',     'meera.iyer@erp.example.edu',    'Professor',           180000.00, NULL, 2),
    (4,  'Rahul',   'Menon',    'rahul.menon@erp.example.edu',   'Associate Professor', 150000.00, NULL, 2),
    (5,  'Sneha',   'Kulkarni', 'girishkadam2634@gmail.com',     'Assistant Professor', 120000.00, NULL, 2),
    (6,  'Arjun',   'Nair',     'arjun.nair@erp.example.edu',    'Professor',           175000.00, NULL, 3),
    (7,  'Divya',   'Hegde',    'divya.hegde@erp.example.edu',   'Assistant Professor', 115000.00, NULL, 3),
    (8,  'Karthik', 'Bhat',     'karthik.bhat@erp.example.edu',  'Associate Professor', 145000.00, NULL, 4),
    (9,  'Priya',   'Das',      'priya.das@erp.example.edu',     'Assistant Professor', 110000.00, NULL, 4),
    (10, 'Nikhil',  'Joshi',    'nikhil.joshi@erp.example.edu',  'Professor',           0.00,      NULL, 4);
-- Employee 10 has no salary set yet: used to demo the "salary not set" error on disburse.
