package coffeeshop.data;

import static coffeeshop.data.StubDatabase.row;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.LocalDate;

import coffeeshop.domain.BloodGroup;
import coffeeshop.domain.Employee;
import coffeeshop.domain.EmployeeCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EmployeeRepositoryTest {

    private StubDatabase db;
    private EmployeeRepository repo;

    @BeforeEach
    void setUp() throws SQLException {
        db = new StubDatabase();
        repo = new EmployeeRepository(db.provider);
    }

    @Test
    void rowIsBuiltIntoAnEmployeeWithTypedFields() throws SQLException {
        db.returnsRows(row("ID", "CF-Sara-0612", "name", "Sara", "email", "sara@shop.test",
                "phone", "0612341234", "address", "12 Main St", "catagory", "Attendant",
                "bloodgroup", "AB-", "JoiningDate", "2025-03-14"));

        Employee e = repo.findAll().get(0);

        assertEquals("SELECT * FROM allemployeeinfo", db.sql());
        assertEquals("CF-Sara-0612", e.getId());
        assertEquals("Sara", e.getName());
        assertEquals("sara@shop.test", e.getEmail());
        assertEquals("0612341234", e.getPhone());
        assertEquals("12 Main St", e.getAddress());
        assertEquals(EmployeeCategory.ATTENDANT, e.getCategory());
        assertEquals(BloodGroup.AB_NEGATIVE, e.getBloodGroup());
        assertEquals(LocalDate.of(2025, 3, 14), e.getJoiningDate());
    }

    @Test
    void oddValuesInOldRowsBecomeEmptyInsteadOfCrashing() throws SQLException {
        db.returnsRows(row("ID", "E9", "name", "Old", "catagory", "Manager",
                "bloodgroup", "", "JoiningDate", "someday"));

        Employee e = repo.findAll().get(0);

        assertEquals("Old", e.getName());
        assertNull(e.getCategory());
        assertNull(e.getBloodGroup());
        assertNull(e.getJoiningDate());
        assertEquals("", e.getEmail());
    }

    @Test
    void saveStoresTheSameTextAsTheOriginalApp() throws SQLException {
        repo.save(Employee.builder().id("E1").name("Sara").email("s@shop.test").phone("0612")
                .address("Rabat").category(EmployeeCategory.ATTENDANT).bloodGroup(BloodGroup.O_POSITIVE)
                .joiningDate(LocalDate.of(2025, 3, 14)).build());

        assertTrue(db.sql().startsWith("INSERT INTO allemployeeinfo"));
        assertEquals("E1", db.param(1));
        assertEquals("Sara", db.param(2));
        assertEquals("s@shop.test", db.param(3));
        assertEquals("0612", db.param(4));
        assertEquals("Rabat", db.param(5));
        assertEquals("Attendant", db.param(6));
        assertEquals("O+", db.param(7));
        assertEquals("2025-03-14", db.param(8));
    }

    @Test
    void saveWithoutOptionalChoicesSendsNull() throws SQLException {
        repo.save(Employee.builder().id("E1").name("Sara").build());
        assertNull(db.param(6));
        assertNull(db.param(7));
        assertNull(db.param(8));
    }

    @Test
    void countReadsTheNumber() throws SQLException {
        db.returnsNumber(4);
        assertEquals(4, repo.count());
        assertEquals("SELECT COUNT(*) FROM allemployeeinfo", db.sql());
    }

    @Test
    void deleteTellsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);
        assertTrue(repo.delete("E1"));
        assertEquals("E1", db.param(1));
    }

    @Test
    void deleteOfUnknownIdReturnsFalse() throws SQLException {
        db.changesRows(0);
        assertFalse(repo.delete("nope"));
    }
}
