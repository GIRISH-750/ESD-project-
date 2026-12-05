package edu.erp.salary.security;

public final class Roles {
    /** Accounts department employee: can view, edit and disburse faculty salary. */
    public static final String ADMIN = "ADMIN";
    /** Faculty member: can only view their own salary history. */
    public static final String USER = "USER";

    private Roles() { }
}
