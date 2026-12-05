package edu.erp.salary;

import edu.erp.salary.security.EmployeeOidcUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** What happens after Google returns a user: which role each email gets, and who is refused. */
@SpringBootTest
@ActiveProfiles("test")
class RoleMappingTest {

    @Autowired
    EmployeeOidcUserService service;

    private static OidcUserRequest googleLogin(String email, boolean verified) {
        ClientRegistration reg = ClientRegistration.withRegistrationId("google")
                .clientId("test").clientSecret("test")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
                .tokenUri("https://oauth2.googleapis.com/token")
                .scope("openid", "email")
                .build(); // no user-info URI: the ID token alone is used, no network call
        Instant now = Instant.now();
        OidcIdToken idToken = new OidcIdToken("id-token", now, now.plusSeconds(60),
                Map.of("sub", "123", "email", email, "email_verified", verified));
        OAuth2AccessToken access = new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, "t", now, now.plusSeconds(60));
        return new OidcUserRequest(reg, access, idToken);
    }

    @Test
    void accountsEmployeeGetsAdmin() {
        var user = service.loadUser(googleLogin("accounts.admin.demo@gmail.com", true));
        assertThat(user.getAuthorities()).extracting(GrantedAuthority::getAuthority).containsExactly("ROLE_ADMIN");
    }

    @Test
    void emailMatchIsCaseInsensitive() {
        var user = service.loadUser(googleLogin("Faculty.User.Demo@Gmail.com", true));
        assertThat(user.getAuthorities()).extracting(GrantedAuthority::getAuthority).containsExactly("ROLE_USER");
    }

    @Test
    void unknownEmailIsRefused() {
        assertThatThrownBy(() -> service.loadUser(googleLogin("stranger@gmail.com", true)))
                .isInstanceOf(OAuth2AuthenticationException.class)
                .hasMessageContaining("not a registered employee");
    }

    @Test
    void unverifiedEmailIsRefused() {
        assertThatThrownBy(() -> service.loadUser(googleLogin("accounts.admin.demo@gmail.com", false)))
                .isInstanceOf(OAuth2AuthenticationException.class);
    }
}
