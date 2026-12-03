package coffeeshop.data;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import coffeeshop.domain.AccountProfile;
import coffeeshop.domain.Role;


public class AccountRepository extends JdbcRepository<AccountProfile> {
    public AccountRepository(ConnectionProvider db) {
        super(db);
    }
    public boolean checkPassword(Role role, String username, String password) {
        return queryInt("SELECT COUNT(*) FROM " + table(role) + " WHERE username = ? AND password = ?",
                username, password) > 0;
    }
    public Optional<AccountProfile> findByUsername(Role role, String username) {
        return queryOne("SELECT * FROM " + table(role) + " WHERE username = ?", username);
    }
    public boolean exists(Role role, String username) {
        return queryInt("SELECT COUNT(*) FROM " + table(role) + " WHERE username = ?", username) > 0;
    }
    public void save(Role role, AccountProfile profile, String password) {
        update("INSERT INTO " + table(role) + " (name, email, phone, username, password, pin)"
                        + " VALUES (?, ?, ?, ?, ?, ?)",
                profile.getName(), profile.getEmail(), profile.getPhone(),
                profile.getUsername(), password, profile.getPin());
    }
    //forgotPassword functionality
    public boolean resetPassword(Role role, String username, String pin, String newPassword) {
        return update("UPDATE " + table(role) + " SET password = ? WHERE username = ? AND pin = ?",
                newPassword, username, pin) > 0;
    }
    public boolean changePassword(Role role, String username, String oldPassword, String newPassword) {
        return update("UPDATE " + table(role) + " SET password = ? WHERE username = ? AND password = ?",
                newPassword, username, oldPassword) > 0;
    }
    public boolean updateDetails(Role role, AccountProfile profile) {
        return update("UPDATE " + table(role) + " SET name = ?, email = ?, phone = ? WHERE username = ?",
                profile.getName(), profile.getEmail(), profile.getPhone(), profile.getUsername()) > 0;
    }
    @Override
    protected AccountProfile mapRow(ResultSet rs) throws SQLException {
        return new AccountProfile(
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("username"),
                rs.getString("pin"));
    }
    //To determine which table to work on in SQL
    private static String table(Role role) {
        return switch (role) {
            case ADMIN -> "adminlogininfo";
            case EMPLOYEE -> "employeelogininfo";
        };
    }
}
