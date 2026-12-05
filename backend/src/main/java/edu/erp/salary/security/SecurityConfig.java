package edu.erp.salary.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.erp.salary.dto.ApiError;
import edu.erp.salary.service.ErpProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestRedirectFilter;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, EmployeeOidcUserService oidcUserService,
                                    ErpProperties props, ObjectMapper json,
                                    ClientRegistrationRepository registrations) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/me", "/api/me/**").authenticated()
                        .requestMatchers("/api/faculty/**", "/api/departments/**", "/api/salary/**").hasRole(Roles.ADMIN)
                        .anyRequest().authenticated())
                .oauth2Login(oauth -> oauth
                        .authorizationEndpoint(a -> a.authorizationRequestResolver(accountChooser(registrations)))
                        .userInfoEndpoint(u -> u.oidcUserService(oidcUserService))
                        .defaultSuccessUrl(props.frontendUrl() + "/", true)
                        .failureHandler((req, res, ex) -> res.sendRedirect(props.frontendUrl() + "/?loginError="
                                + URLEncoder.encode(ex.getMessage(), StandardCharsets.UTF_8))))
                .logout(l -> l
                        .logoutUrl("/api/logout") // POST only, because CSRF is on
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                // The React app reads the XSRF-TOKEN cookie and sends it back as the X-XSRF-TOKEN header.
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(eagerCsrfHandler()))
                .exceptionHandling(ex -> ex
                        // API calls get JSON 401/403 instead of a redirect to Google.
                        .defaultAuthenticationEntryPointFor(
                                (req, res, e) -> writeError(json, req, res, HttpStatus.UNAUTHORIZED, "Please log in first"),
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                        .accessDeniedHandler((req, res, e) -> writeError(json, req, res, HttpStatus.FORBIDDEN,
                                e instanceof CsrfException
                                        ? "Security token missing or expired. Refresh the page and try again."
                                        : "Only Accounts department employees can do this")));
        return http.build();
    }

    /**
     * Adds prompt=select_account to the Google login URL, so Google always shows the account
     * chooser instead of silently reusing the account already signed in to the browser.
     * This is what lets you switch between the Admin and the Faculty Gmail account.
     */
    private static OAuth2AuthorizationRequestResolver accountChooser(ClientRegistrationRepository registrations) {
        DefaultOAuth2AuthorizationRequestResolver resolver = new DefaultOAuth2AuthorizationRequestResolver(
                registrations, OAuth2AuthorizationRequestRedirectFilter.DEFAULT_AUTHORIZATION_REQUEST_BASE_URI);
        resolver.setAuthorizationRequestCustomizer(c -> c.additionalParameters(p -> p.put("prompt", "select_account")));
        return resolver;
    }

    /** Loads the token on every request so the XSRF-TOKEN cookie is always set; accepts the raw header value. */
    private static CsrfTokenRequestAttributeHandler eagerCsrfHandler() {
        CsrfTokenRequestAttributeHandler handler = new CsrfTokenRequestAttributeHandler();
        handler.setCsrfRequestAttributeName(null);
        return handler;
    }

    private static void writeError(ObjectMapper json, HttpServletRequest req, HttpServletResponse res,
                                   HttpStatus status, String message) throws IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        json.writeValue(res.getOutputStream(),
                new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, req.getRequestURI(), null));
    }

}
