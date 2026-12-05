-- alter_departments.sql : constraints for departments
ALTER TABLE departments
    ADD CONSTRAINT uq_departments_name UNIQUE (name),
    ADD CONSTRAINT chk_departments_capacity CHECK (capacity > 0);
