package coffeeshop.domain;

import java.time.LocalDate;

public final class Employee {

    private final String id;
    private final String name;
    private final String email;
    private final String phone;
    private final String address;
    private final EmployeeCategory category;
    private final BloodGroup bloodGroup;
    private final LocalDate joiningDate;

    private Employee(Builder b) {
        this.id = Checks.requireText(b.id, "Employee ID");
        this.name = Checks.requireText(b.name, "Employee name");
        this.email = Checks.optionalText(b.email);
        this.phone = Checks.optionalText(b.phone);
        this.address = Checks.optionalText(b.address);
        this.category = b.category;
        this.bloodGroup = b.bloodGroup;
        this.joiningDate = b.joiningDate;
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

    public static final class Builder {

        private String id;
        private String name;
        private String email;
        private String phone;
        private String address;
        private EmployeeCategory category;
        private BloodGroup bloodGroup;
        private LocalDate joiningDate;

        private Builder() {
        }

        public Builder id(String value) {
            id = value;
            return this;
        }

        public Builder name(String value) {
            name = value;
            return this;
        }

        public Builder email(String value) {
            email = value;
            return this;
        }

        public Builder phone(String value) {
            phone = value;
            return this;
        }

        public Builder address(String value) {
            address = value;
            return this;
        }

        public Builder category(EmployeeCategory value) {
            category = value;
            return this;
        }

        public Builder bloodGroup(BloodGroup value) {
            bloodGroup = value;
            return this;
        }

        public Builder joiningDate(LocalDate value) {
            joiningDate = value;
            return this;
        }

        public Employee build() {
            return new Employee(this);
        }
    }
}