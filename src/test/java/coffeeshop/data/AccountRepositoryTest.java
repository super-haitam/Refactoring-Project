package coffeeshop.data;

import static coffeeshop.data.StubDatabase.row;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import coffeeshop.domain.AccountProfile;
import coffeeshop.domain.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccountRepositoryTest {

    private StubDatabase db;
    private AccountRepository repo;

    @BeforeEach
    void setUp() throws SQLException {
        db = new StubDatabase();
        repo = new AccountRepository(db.provider);
    }

    @Test
    void roleChoosesTheTable() throws SQLException {
        repo.checkPassword(Role.ADMIN, "boss", "pw");
        assertTrue(db.sql().contains("FROM adminlogininfo"));

        StubDatabase employeeDb = new StubDatabase();
        new AccountRepository(employeeDb.provider).checkPassword(Role.EMPLOYEE, "sara", "pw");
        assertTrue(employeeDb.sql().contains("FROM employeelogininfo"));
    }

    @Test
    void checkPasswordIsTrueOnlyWhenARowMatches() throws SQLException {
        db.returnsNumber(1);
        assertTrue(repo.checkPassword(Role.EMPLOYEE, "sara", "secret"));
        assertEquals("sara", db.param(1));
        assertEquals("secret", db.param(2));
    }

    @Test
    void checkPasswordIsFalseWhenNothingMatches() throws SQLException {
        db.returnsNumber(0);
        assertFalse(repo.checkPassword(Role.EMPLOYEE, "sara", "wrong"));
    }

    @Test
    void injectionInThePasswordIsJustAValue() throws SQLException {
        repo.checkPassword(Role.EMPLOYEE, "sara", "' OR '1'='1");
        assertFalse(db.sql().contains("'1'='1"));
        assertEquals("' OR '1'='1", db.param(2));
    }

    @Test
    void findByUsernameMapsTheProfile() throws SQLException {
        db.returnsRows(row("name", "Sara", "email", "s@shop.test", "phone", "0612",
                "username", "sara", "pin", "1234"));

        AccountProfile p = repo.findByUsername(Role.EMPLOYEE, "sara").orElseThrow();

        assertEquals(new AccountProfile("Sara", "s@shop.test", "0612", "sara", "1234"), p);
        assertEquals("sara", db.param(1));
    }

    @Test
    void saveSendsTheProfileAndThePassword() throws SQLException {
        repo.save(Role.EMPLOYEE, new AccountProfile("Sara", "s@shop.test", "0612", "sara", "1234"), "secret");

        assertTrue(db.sql().startsWith("INSERT INTO employeelogininfo"));
        assertEquals("Sara", db.param(1));
        assertEquals("s@shop.test", db.param(2));
        assertEquals("0612", db.param(3));
        assertEquals("sara", db.param(4));
        assertEquals("secret", db.param(5));
        assertEquals("1234", db.param(6));
    }

    @Test
    void resetPasswordNeedsUsernameAndPinToMatch() throws SQLException {
        db.changesRows(1);
        assertTrue(repo.resetPassword(Role.ADMIN, "boss", "9999", "new"));
        assertTrue(db.sql().contains("WHERE username = ? AND pin = ?"));
        assertEquals("new", db.param(1));
        assertEquals("boss", db.param(2));
        assertEquals("9999", db.param(3));
    }

    @Test
    void resetPasswordWithWrongPinReturnsFalse() throws SQLException {
        db.changesRows(0);
        assertFalse(repo.resetPassword(Role.ADMIN, "boss", "0000", "new"));
    }

    @Test
    void changePasswordNeedsTheOldPassword() throws SQLException {
        db.changesRows(1);
        assertTrue(repo.changePassword(Role.EMPLOYEE, "sara", "old", "new"));
        assertTrue(db.sql().contains("WHERE username = ? AND password = ?"));
        assertEquals("new", db.param(1));
        assertEquals("sara", db.param(2));
        assertEquals("old", db.param(3));
    }

    @Test
    void updateDetailsChangesOnlyNameEmailAndPhone() throws SQLException {
        db.changesRows(1);
        repo.updateDetails(Role.EMPLOYEE, new AccountProfile("Sara B", "new@shop.test", "0700", "sara", "1234"));

        assertTrue(db.sql().contains("SET name = ?, email = ?, phone = ? WHERE username = ?"));
        assertFalse(db.sql().contains("password"));
        assertEquals("Sara B", db.param(1));
        assertEquals("sara", db.param(4));
    }
}