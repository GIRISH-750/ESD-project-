package edu.erp.salary.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** One salary disbursement. */
@Entity
@Table(name = "employee_salary")
public class EmployeeSalary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    private String description;

    protected EmployeeSalary() { }

    public EmployeeSalary(Employee employee, LocalDate paymentDate, BigDecimal amount, String description) {
        this.employee = employee;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.description = description;
    }

    public Integer getId() { return id; }
    public Employee getEmployee() { return employee; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
}
