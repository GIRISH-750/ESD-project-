package edu.erp.salary.dto;

import edu.erp.salary.entity.EmployeeSalary;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalaryPaymentView(Integer id, Integer employeeId, String name, String department,
                                LocalDate paymentDate, BigDecimal amount, String description) {

    public static SalaryPaymentView of(EmployeeSalary s) {
        var e = s.getEmployee();
        return new SalaryPaymentView(s.getId(), e.getEmployeeId(), e.getFullName(),
                e.getDepartment().getName(), s.getPaymentDate(), s.getAmount(), s.getDescription());
    }
}
