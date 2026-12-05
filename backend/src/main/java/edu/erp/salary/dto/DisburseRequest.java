package edu.erp.salary.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * Disburse one month's salary to one or more faculty.
 * paymentDate defaults to today; description defaults to "Salary for <Month YYYY>".
 */
public record DisburseRequest(
        @NotEmpty(message = "Select at least one faculty member")
        @Size(max = 500, message = "At most 500 faculty can be paid at once")
        List<@NotNull(message = "Faculty id cannot be null") Integer> employeeIds,

        @PastOrPresent(message = "Payment date cannot be in the future")
        LocalDate paymentDate,

        @Size(max = 255, message = "Description can be at most 255 characters")
        String description) {
}
