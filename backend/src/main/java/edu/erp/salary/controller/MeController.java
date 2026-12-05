package edu.erp.salary.controller;

import edu.erp.salary.dto.CurrentUserView;
import edu.erp.salary.dto.SalaryPaymentView;
import edu.erp.salary.entity.Employee;
import edu.erp.salary.security.CurrentUser;
import edu.erp.salary.service.SalaryService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints about the logged-in user, for both roles. */
@RestController
@RequestMapping("/api/me")
public class MeController {

    private final CurrentUser currentUser;
    private final SalaryService service;

    public MeController(CurrentUser currentUser, SalaryService service) {
        this.currentUser = currentUser;
        this.service = service;
    }

    @GetMapping
    public CurrentUserView me(Authentication auth) {
        Employee e = currentUser.employee(auth);
        return new CurrentUserView(e.getEmployeeId(), e.getFullName(), e.getEmail(), currentUser.role(auth));
    }

    /** A faculty member's own salary history (empty for accounts staff, who are not faculty). */
    @GetMapping("/salary")
    public List<SalaryPaymentView> mySalary(Authentication auth) {
        Employee e = currentUser.employee(auth);
        return service.isFaculty(e) ? service.myHistory(e.getEmployeeId()) : List.of();
    }
}
