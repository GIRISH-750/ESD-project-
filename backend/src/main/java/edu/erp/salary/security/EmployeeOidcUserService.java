package edu.erp.salary.security;

import edu.erp.salary.entity.Employee;
import edu.erp.salary.repository.EmployeeRepository;
import edu.erp.salary.service.ErpProperties;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Runs after Google confirms who the user is. Looks the Google email up in the employees table
 * and gives the role: Accounts department -> ADMIN, faculty -> USER, anyone else is refused.
 */
@Component
public class EmployeeOidcUserService extends OidcUserService {

    private final EmployeeRepository employees;
    private final ErpProperties props;

    public EmployeeOidcUserService(EmployeeRepository employees, ErpProperties props) {
        this.employees = employees;
        this.props = props;
    }

    @Override
    @Transactional(readOnly = true)
    public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
        OidcUser google = super.loadUser(request);
        String email = google.getEmail();
        if (email == null || !Boolean.TRUE.equals(google.getEmailVerified())) {
            throw refuse("unverified_email", "Your Google account has no verified email");
        }
        Employee employee = employees.findByEmailIgnoreCase(email)
                .orElseThrow(() -> refuse("not_registered", email + " is not a registered employee"));

        String role = roleOf(employee);
        if (role == null) {
            throw refuse("no_access", email + " has no access to salary disbursement");
        }
        return new DefaultOidcUser(List.of(new SimpleGrantedAuthority("ROLE_" + role)),
                google.getIdToken(), google.getUserInfo(), "email");
    }

    public String roleOf(Employee e) {
        if (e.getDepartment().getName().equalsIgnoreCase(props.adminDepartment())) {
            return Roles.ADMIN;
        }
        if (props.facultyTitles().contains(e.getTitle())) {
            return Roles.USER;
        }
        return null;
    }

    private static OAuth2AuthenticationException refuse(String code, String message) {
        return new OAuth2AuthenticationException(new OAuth2Error(code, message, null), message);
    }
}
