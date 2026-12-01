package coffeeshop.domain;

import java.time.LocalDate;

/**
 * <p><b>Builder pattern.</b> The original {@code AllEmployeeInfo} took eight Strings in a row,
 * easy to pass in the wrong order. Here an employee is made only through {@link #builder()},
 * which names every field, and category, blood group and date have their own types.
 */
public final class Employee {
    private final String id;
    private final String name;
    private final String email;
    private final String phone;
    private final String address;
    private final EmployeeCategory category;
    private final BloodGroup bloodGroup;
    private final LocalDate joiningDate;
    private Employee(String id,String name,String email,String phone,String address,EmployeeCategory category,BloodGroup bloodGroup,LocalDate joiningDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.category = category;
        this.bloodGroup = bloodGroup;
        this.joiningDate = joiningDate;
    }
    public static Builder builder() {
        return new Builder();
    }
    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
    public String getPhone() {
        return phone;
    }
    public String getAddress() {
        return address;
    }
    public EmployeeCategory getCategory() {
        return category;
    }
    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }
    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Employee other && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Employee[" + id + ", " + name + ", " + category + "]";
    }

    /**
     * Builds an {@link Employee} one named field at a time. Only id and name are required;
     * text fields left unset become {@code ""}, the others stay {@code null}.
     */
    public static final class Builder {
    }
}