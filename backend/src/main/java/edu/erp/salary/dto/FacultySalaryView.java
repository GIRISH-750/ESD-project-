package edu.erp.salary.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A faculty member as shown in the disbursement table. */
public record FacultySalaryView(
        Integer employeeId,
        String name,
        String email,
        String title,
        String department,
        BigDecimal salary,
        LocalDate lastPaidOn,
        boolean paidThisMonth) {
}
