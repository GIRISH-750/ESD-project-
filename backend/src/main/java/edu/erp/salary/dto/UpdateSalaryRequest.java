package edu.erp.salary.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdateSalaryRequest(
        @NotNull(message = "Salary is required")
        @DecimalMin(value = "0.01", message = "Salary must be greater than 0")
        @DecimalMax(value = "10000000", message = "Salary cannot exceed 1,00,00,000")
        @Digits(integer = 10, fraction = 2, message = "Salary can have at most 2 decimal places")
        BigDecimal salary) {
}
