package edu.erp.salary.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DisburseResult(LocalDate paymentDate, int count, BigDecimal totalAmount,
                             List<SalaryPaymentView> payments) {
}
