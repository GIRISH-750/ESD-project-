package edu.erp.salary.controller;

import edu.erp.salary.dto.*;
import edu.erp.salary.service.SalaryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Accounts department (ADMIN) endpoints for use case 6.4. Access is restricted in SecurityConfig. */
@RestController
@RequestMapping("/api")
@Validated
public class FacultySalaryController {

    private final SalaryService service;

    public FacultySalaryController(SalaryService service) {
        this.service = service;
    }

    @GetMapping("/departments")
    public List<DepartmentView> departments() {
        return service.listDepartments();
    }

    @GetMapping("/faculty")
    public List<FacultySalaryView> faculty(
            @RequestParam(required = false) @Positive(message = "departmentId must be positive") Integer departmentId) {
        return service.listFaculty(departmentId);
    }

    @PutMapping("/faculty/{employeeId}/salary")
    public FacultySalaryView updateSalary(
            @PathVariable @Positive(message = "employeeId must be positive") Integer employeeId,
            @Valid @RequestBody UpdateSalaryRequest body) {
        return service.updateSalary(employeeId, body.salary());
    }

    @PostMapping("/salary/disburse")
    @ResponseStatus(HttpStatus.CREATED)
    public DisburseResult disburse(@Valid @RequestBody DisburseRequest body) {
        return service.disburse(body);
    }

    @GetMapping("/salary/history")
    public List<SalaryPaymentView> history(
            @RequestParam(required = false) @Positive(message = "employeeId must be positive") Integer employeeId) {
        return service.history(employeeId);
    }
}
