package edu.erp.salary.exception;

import java.util.Map;

/** A request that is well formed but breaks a rule, e.g. paying someone twice in a month. Mapped to 409. */
public class BusinessRuleException extends RuntimeException {
    private final Map<String, String> details;

    public BusinessRuleException(String message) { this(message, Map.of()); }

    public BusinessRuleException(String message, Map<String, String> details) {
        super(message);
        this.details = details;
    }

    public Map<String, String> getDetails() { return details; }
}
