package coffeeshop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import coffeeshop.data.AccountRepository;
import coffeeshop.domain.AccountProfile;
import coffeeshop.domain.Role;
import coffeeshop.domain.UserSession;

/**
 * AuthService with a stubbed AccountRepository: no database. Each test says what the
 * repository answers, calls the service, then checks the result or what was sent to the repository.
 */
class AuthServiceTest {

    private AccountRepository accounts;
    private AuthService auth;

    @BeforeEach
    void setUp() {
        accounts = mock(AccountRepository.class);
        auth = new AuthService(accounts);
    }

    // ---- login ----

    @Test
    void loginWithRightPasswordGivesASession() {
        when(accounts.checkPassword(Role.ADMIN, "boss", "pw")).thenReturn(true);

        Optional<UserSession> session = auth.login(Role.ADMIN, " boss ", "pw");

        assertEquals(new UserSession(Role.ADMIN, "boss"), session.orElseThrow());
    }

    @Test
    void loginWithWrongPasswordGivesNothing() {
        when(accounts.checkPassword(Role.EMPLOYEE, "sara", "bad")).thenReturn(false);

        assertTrue(auth.login(Role.EMPLOYEE, "sara", "bad").isEmpty());
    }

    @Test
    void loginWithEmptyFieldOrNoRoleIsRefusedBeforeTheDatabase() {
        assertMessage(AuthService.FILL_ALL, () -> auth.login(Role.EMPLOYEE, "", "pw"));
        assertMessage(AuthService.FILL_ALL, () -> auth.login(Role.EMPLOYEE, "sara", "  "));
        assertMessage(AuthService.FILL_ALL, () -> auth.login(null, "sara", "pw"));
        verifyNoInteractions(accounts);
    }

    // ---- sign up ----

    @Test
    void signUpSavesAnEmployeeAccount() {
        auth.signUp("Sara", "s@x.com", "0612", "sara", "pw", "1234");

        verify(accounts).save(Role.EMPLOYEE, new AccountProfile("Sara", "s@x.com", "0612", "sara", "1234"), "pw");
    }

    @Test
    void signUpWithTakenUsernameIsRefused() {
        when(accounts.exists(Role.EMPLOYEE, "sara")).thenReturn(true);

        assertMessage("This username is already taken",
                () -> auth.signUp("Sara", "s@x.com", "0612", "sara", "pw", "1234"));
        verify(accounts, never()).save(any(), any(), anyString());
    }

    @Test
    void signUpWithoutPinIsRefused() {
        assertMessage(AuthService.FILL_ALL, () -> auth.signUp("Sara", "", "", "sara", "pw", ""));
        verifyNoInteractions(accounts);
    }

    // ---- forgot password ----

    @Test
    void resetPasswordWithRightPinWorks() {
        when(accounts.resetPassword(Role.EMPLOYEE, "sara", "1234", "new")).thenReturn(true);

        auth.resetPassword(Role.EMPLOYEE, "sara", "1234", "new", "new");

        verify(accounts).resetPassword(Role.EMPLOYEE, "sara", "1234", "new");
    }

    @Test
    void resetPasswordWithWrongPinIsRefused() {
        when(accounts.resetPassword(Role.EMPLOYEE, "sara", "0000", "new")).thenReturn(false);

        assertMessage(AuthService.INVALID, () -> auth.resetPassword(Role.EMPLOYEE, "sara", "0000", "new", "new"));
    }

    @Test
    void resetPasswordWithDifferentConfirmationIsRefused() {
        assertMessage(AuthService.NO_MATCH, () -> auth.resetPassword(Role.EMPLOYEE, "sara", "1234", "new", "neW"));
        verifyNoInteractions(accounts);
    }

    // ---- settings ----

    private final UserSession sara = new UserSession(Role.EMPLOYEE, "sara");
    private final AccountProfile saraProfile = new AccountProfile("Sara", "s@x.com", "0612", "sara", "1234");

    @Test
    void loadProfileReturnsTheSignedInAccount() {
        when(accounts.findByUsername(Role.EMPLOYEE, "sara")).thenReturn(Optional.of(saraProfile));

        assertEquals(saraProfile, auth.loadProfile(sara));
    }

    @Test
    void loadProfileOfMissingAccountIsRefused() {
        // the stub answers Optional.empty() by default
        assertMessage("Account not found: sara", () -> auth.loadProfile(sara));
    }

    @Test
    void updateProfileKeepsUsernameAndPin() {
        when(accounts.findByUsername(Role.EMPLOYEE, "sara")).thenReturn(Optional.of(saraProfile));

        auth.updateProfile(sara, "Sara B", "new@x.com", "0700");

        verify(accounts).updateDetails(Role.EMPLOYEE, new AccountProfile("Sara B", "new@x.com", "0700", "sara", "1234"));
    }

    @Test
    void updateProfileWithEmptyNameIsRefused() {
        assertMessage(AuthService.FILL_ALL, () -> auth.updateProfile(sara, " ", "a@b.c", "1"));
        verifyNoInteractions(accounts);
    }

    @Test
    void changePasswordWithRightOldPasswordWorks() {
        when(accounts.changePassword(Role.EMPLOYEE, "sara", "old", "new")).thenReturn(true);

        auth.changePassword(sara, "old", "new", "new");

        verify(accounts).changePassword(Role.EMPLOYEE, "sara", "old", "new");
    }

    @Test
    void changePasswordWithWrongOldPasswordIsRefused() {
        when(accounts.changePassword(Role.EMPLOYEE, "sara", "bad", "new")).thenReturn(false);

        assertMessage(AuthService.INVALID, () -> auth.changePassword(sara, "bad", "new", "new"));
    }

    @Test
    void changePasswordWithDifferentConfirmationIsRefused() {
        assertMessage(AuthService.NO_MATCH, () -> auth.changePassword(sara, "old", "new", "other"));
        verifyNoInteractions(accounts);
    }

    private static void assertMessage(String expected, Runnable action) {
        assertEquals(expected, assertThrows(ValidationException.class, action::run).getMessage());
    }
}