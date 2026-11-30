package coffeeshop.domain;

/**
 * Who is signed in. ADMIN can do everything an EMPLOYEE can, plus dashboard stats, employees and sales.
 */
public enum Role {
    ADMIN,
    EMPLOYEE
}
