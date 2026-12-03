package coffeeshop.service;
import java.util.Optional;
import coffeeshop.data.AccountRepository;
import coffeeshop.domain.AccountProfile;
import coffeeshop.domain.Role;
import coffeeshop.domain.UserSession;


public class AuthService {
    //Error messages
    static final String FILL_ALL = "Please make sure all fields are filled in correctly";
    static final String NO_MATCH = "Passwords don't match";
    static final String INVALID = "Invalid information";
    private final AccountRepository accounts;
    //Dependency injection
    public AuthService(AccountRepository accounts) {
        this.accounts = accounts;
    }
    public Optional<UserSession> login(Role role, String username, String password) {
        InputChecks.requireChosen(FILL_ALL, role);
        InputChecks.requireFilled(FILL_ALL, username, password);
        if (!accounts.checkPassword(role, username.trim(), password)) {
            return Optional.empty();
        }
        return Optional.of(new UserSession(role, username.trim()));
    }
    public void signUp(String name, String email, String phone, String username, String password, String pin) {
        InputChecks.requireFilled(FILL_ALL, name, username, password, pin);
        if (accounts.exists(Role.EMPLOYEE, username.trim())) {
            throw new ValidationException("This username is already taken");
        }
        accounts.save(Role.EMPLOYEE, new AccountProfile(name, email, phone, username, pin), password);
    }
    public void resetPassword(Role role, String username, String pin, String newPassword, String confirmPassword) {
        InputChecks.requireChosen(FILL_ALL, role);
        InputChecks.requireFilled(FILL_ALL, username, pin, newPassword, confirmPassword);
        requireSame(newPassword, confirmPassword);
        if (!accounts.resetPassword(role, username.trim(), pin.trim(), newPassword)) {
            throw new ValidationException(INVALID);
        }
    }
    //Creates an account profile from a session using db
    public AccountProfile loadProfile(UserSession session) {
        return accounts.findByUsername(session.getRole(), session.getUsername())
                .orElseThrow(() -> new ValidationException("Account not found: " + session.getUsername()));
    }
    public void updateProfile(UserSession session, String name, String email, String phone) {
        InputChecks.requireFilled(FILL_ALL, name);
        AccountProfile current = loadProfile(session);
        accounts.updateDetails(session.getRole(),
                new AccountProfile(name, email, phone, current.getUsername(), current.getPin()));
    }
    public void changePassword(UserSession session, String oldPassword, String newPassword, String confirmPassword) {
        InputChecks.requireFilled(FILL_ALL, oldPassword, newPassword, confirmPassword);
        requireSame(newPassword, confirmPassword);
        if (!accounts.changePassword(session.getRole(), session.getUsername(), oldPassword, newPassword)) {
            throw new ValidationException(INVALID);
        }
    }
    private static void requireSame(String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new ValidationException(NO_MATCH);
        }
    }
}
