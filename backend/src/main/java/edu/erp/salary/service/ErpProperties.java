package edu.erp.salary.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Set;

/**
 * Settings under "erp." in application.properties.
 *
 * @param adminDepartment department whose employees get the ADMIN role (may disburse salary)
 * @param facultyTitles   employee titles that count as faculty (get the USER role)
 * @param frontendUrl     where the browser is sent after login / logout
 */
@ConfigurationProperties(prefix = "erp")
public record ErpProperties(String adminDepartment, Set<String> facultyTitles, String frontendUrl) {
}
