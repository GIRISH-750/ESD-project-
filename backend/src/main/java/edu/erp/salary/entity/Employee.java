package edu.erp.salary.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private Integer employeeId;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", length = 50)
    private String lastName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 50)
    private String title;

    /** Current monthly salary. Added by alter_employees.sql. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal salary;

    @Column(name = "photograph_path")
    private String photographPath;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department", nullable = false)
    private Department department;


    public Integer getEmployeeId() { return employeeId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getTitle() { return title; }
    public BigDecimal getSalary() { return salary; }
    public String getPhotographPath() { return photographPath; }
    public Department getDepartment() { return department; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }

    public String getFullName() {
        return lastName == null || lastName.isBlank() ? firstName : firstName + " " + lastName;
    }
}
