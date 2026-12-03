package coffeeshop.domain;

import java.util.Objects;

//Created in AppController at sign up destroyed at sign out
public final class UserSession {
    private final Role role;
    private final String username;
    public UserSession(Role role, String username) {
        this.role = Objects.requireNonNull(role, "role");
        this.username = Checks.requireText(username, "Username");
    }
    public Role getRole() {
        return role;
    }
    public String getUsername() {
        return username;
    }
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof UserSession other
                && role == other.role && username.equals(other.username));
    }
    @Override
    public int hashCode() {
        return Objects.hash(role, username);
    }
    @Override
    public String toString() {
        return "UserSession[" + role + ", " + username + "]";
    }
}
