package edu.erp.salary;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end API tests on the seeded data. "Today" is fixed at 5 Dec 2026.
 * Seed: faculty 3-6 paid for Nov 2026, faculty 7-9 not paid for Nov, faculty 10 has no salary set.
 * Each test is rolled back.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SalaryApiTest {

    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-12-05T06:00:00Z"), ZoneId.of("Asia/Kolkata"));
        }
    }

    @Autowired
    MockMvc mvc;

    static RequestPostProcessor admin() {
        return oidcLogin().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                .idToken(t -> t.claim("email", "accounts.admin.demo@gmail.com"));
    }

    static RequestPostProcessor faculty() {
        return oidcLogin().authorities(new SimpleGrantedAuthority("ROLE_USER"))
                .idToken(t -> t.claim("email", "faculty.user.demo@gmail.com"));
    }

    // ---------- normal flow ----------

    @Test
    void adminListsFacultyWithSalaryAndPaidStatus() throws Exception {
        mvc.perform(get("/api/faculty").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(8)))
                .andExpect(jsonPath("$[?(@.employeeId==3)].lastPaidOn").value(contains("2026-11-30")));
    }

    @Test
    void adminFiltersByDepartment() throws Exception {
        mvc.perform(get("/api/faculty").param("departmentId", "3").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void adminUpdatesSalary() throws Exception {
        mvc.perform(put("/api/faculty/10/salary").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"salary\": 160000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salary").value(160000));
    }

    @Test
    void adminDisbursesToSelectedFaculty() throws Exception {
        mvc.perform(post("/api/salary/disburse").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"employeeIds\": [7, 8, 9], \"paymentDate\": \"2026-11-30\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.count").value(3))
                .andExpect(jsonPath("$.totalAmount").value(370000.00))
                .andExpect(jsonPath("$.payments[0].description").value("Salary for November 2026"));

        mvc.perform(get("/api/salary/history").param("employeeId", "7").with(admin()))
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void disburseDefaultsToToday() throws Exception {
        mvc.perform(post("/api/salary/disburse").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"employeeIds\": [3]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentDate").value("2026-12-05"));
    }

    @Test
    void facultySeesOwnHistoryAndRole() throws Exception {
        mvc.perform(get("/api/me").with(faculty()))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.employeeId").value(3));
        mvc.perform(get("/api/me/salary").with(faculty()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].employeeId", everyItem(is(3))));
    }

    // ---------- exception flow ----------

    @Test
    void notLoggedInGets401Json() throws Exception {
        mvc.perform(get("/api/faculty"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Please log in first"));
    }

    @Test
    void facultyCannotDisburse() throws Exception {
        mvc.perform(post("/api/salary/disburse").with(faculty()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"employeeIds\": [3]}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/faculty").with(faculty())).andExpect(status().isForbidden());
    }

    @Test
    void missingCsrfIsForbidden() throws Exception {
        mvc.perform(post("/api/salary/disburse").with(admin())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"employeeIds\": [7]}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(startsWith("Security token")));
    }

    @Test
    void payingTwiceInAMonthIsRejectedAndNothingIsPaid() throws Exception {
        mvc.perform(post("/api/salary/disburse").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"employeeIds\": [7, 3], \"paymentDate\": \"2026-11-30\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.details['3 (Meera Iyer)']").value("has already been paid for November 2026"));
        // all-or-nothing: 7 was not paid either
        mvc.perform(get("/api/salary/history").param("employeeId", "7").with(admin()))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void cannotPayNonFacultyOrUnsetSalary() throws Exception {
        mvc.perform(post("/api/salary/disburse").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"employeeIds\": [1, 10]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.details['1 (Asha Rao)']").value("is not a faculty member"))
                .andExpect(jsonPath("$.details['10 (Nikhil Joshi)']").value("has no salary set"));
    }

    @Test
    void unknownEmployeeIs404() throws Exception {
        mvc.perform(post("/api/salary/disburse").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"employeeIds\": [999]}"))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/faculty/999/salary").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"salary\": 1000}"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/faculty").param("departmentId", "99").with(admin()))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidInputIs400() throws Exception {
        mvc.perform(post("/api/salary/disburse").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"employeeIds\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.employeeIds").value("Select at least one faculty member"));
        mvc.perform(post("/api/salary/disburse").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"employeeIds\": [7], \"paymentDate\": \"2027-01-01\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/faculty/3/salary").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"salary\": -5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.salary").value("Salary must be greater than 0"));
        mvc.perform(put("/api/faculty/3/salary").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/faculty").param("departmentId", "abc").with(admin()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/faculty").param("departmentId", "-1").with(admin()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void wrongMethodIs405AndUnknownPathIs404() throws Exception {
        mvc.perform(delete("/api/faculty/3/salary").with(admin()).with(csrf()))
                .andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/api/nothing-here").with(admin()))
                .andExpect(status().isNotFound());
    }

    @Test
    void logoutReturns204() throws Exception {
        mvc.perform(post("/api/logout").with(admin()).with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void historyOfNonFacultyIs409() throws Exception {
        mvc.perform(get("/api/salary/history").param("employeeId", "1").with(admin()))
                .andExpect(status().isConflict());
    }

    @Test
    void googleLoginAlwaysShowsAccountChooser() throws Exception {
        mvc.perform(get("/oauth2/authorization/google"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", startsWith("https://accounts.google.com/")))
                .andExpect(header().string("Location", containsString("prompt=select_account")));
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        mvc.perform(post("/api/logout").with(admin()).with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("JSESSIONID", 0));
    }
}
