package edu.erp.salary.security;

import edu.erp.salary.entity.Employee;
import edu.erp.salary.exception.NotFoundException;
import edu.erp.salary.repository.EmployeeRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

/** Finds the employee row for whoever is logged in. */
@Component
public class CurrentUser {

    private final EmployeeRepository employees;

    public CurrentUser(EmployeeRepository employees) {
        this.employees = employees;
    }

    public Employee employee(Authentication auth) {
        String email = switch (auth.getPrincipal()) {
            case OidcUser u -> u.getEmail();
            case OAuth2User u -> u.getAttribute("email");
            default -> auth.getName();
        };
        return employees.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Logged-in user " + email + " is no longer an employee"));
    }

    public String role(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .findFirst().orElse("");
    }
}
