package coffeeshop.domain;

import java.util.Objects;

/**
 * The details of a login account (tables {@code adminlogininfo} / {@code employeelogininfo}):
 * name, email, phone, username and recovery PIN.
 *
 * <p>The password is not part of the profile. It is only ever passed on its own, to sign up,
 * sign in or change it, so a profile can be shown on the settings screen without carrying it.
 */
public final class AccountProfile {
    private final String name;
    private final String email;
    private final String phone;
    private final String username;
    private final String pin;
    public AccountProfile(String name, String email, String phone, String username, String pin) {
        this.name = Checks.requireText(name, "Name");
        this.email = Checks.optionalText(email);
        this.phone = Checks.optionalText(phone);
        this.username = Checks.requireText(username, "Username");
        this.pin = Checks.requireText(pin, "PIN");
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
    public String getUsername() {
        return username;
    }
    public String getPin() {
        return pin;
    }
    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof AccountProfile other
                && name.equals(other.name) && email.equals(other.email) && phone.equals(other.phone)
                && username.equals(other.username) && pin.equals(other.pin));
    }
    @Override
    public int hashCode() {
        return Objects.hash(name, email, phone, username, pin);
    }
    @Override
    public String toString() {
        return "AccountProfile[" + username + ", " + name + ", " + email + ", " + phone + "]";
    }
}