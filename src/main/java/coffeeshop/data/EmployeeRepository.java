package coffeeshop.data;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import coffeeshop.domain.BloodGroup;
import coffeeshop.domain.Employee;
import coffeeshop.domain.EmployeeCategory;

/**
 * Staff records (table {@code allemployeeinfo}). Category, blood group and joining date are
 * stored as text, as in the original app (the date as {@code 2026-12-01}).
 */
public class EmployeeRepository extends JdbcRepository<Employee> {

    public EmployeeRepository(ConnectionProvider db) {
        super(db);
    }

    public List<Employee> findAll() {
        return query("SELECT * FROM allemployeeinfo");
    }

    public void save(Employee e) {
        update("INSERT INTO allemployeeinfo (ID, name, email, phone, address, catagory, bloodgroup, JoiningDate)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                e.getId(), e.getName(), e.getEmail(), e.getPhone(), e.getAddress(),
                e.getCategory() == null ? null : e.getCategory().label(),
                e.getBloodGroup() == null ? null : e.getBloodGroup().label(),
                e.getJoiningDate() == null ? null : e.getJoiningDate().toString());
    }

    public boolean delete(String id) {
        return update("DELETE FROM allemployeeinfo WHERE ID = ?", id) > 0;
    }

    /** Number of employees (dashboard). */
    public int count() {
        return queryInt("SELECT COUNT(*) FROM allemployeeinfo");
    }

    /** Uses the Builder, so each column is named and typed. */
    @Override
    protected Employee mapRow(ResultSet rs) throws SQLException {
        return Employee.builder()
                .id(rs.getString("ID"))
                .name(rs.getString("name"))
                .email(rs.getString("email"))
                .phone(rs.getString("phone"))
                .address(rs.getString("address"))
                .category(categoryOrNull(rs.getString("catagory")))
                .bloodGroup(bloodGroupOrNull(rs.getString("bloodgroup")))
                .joiningDate(dateOrNull(rs.getString("JoiningDate")))
                .build();
    }

    // Old rows may hold empty or unexpected text; show those fields as empty instead of failing.

    private static EmployeeCategory categoryOrNull(String label) {
        try {
            return label == null || label.isBlank() ? null : EmployeeCategory.fromLabel(label);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static BloodGroup bloodGroupOrNull(String label) {
        try {
            return label == null || label.isBlank() ? null : BloodGroup.fromLabel(label);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static LocalDate dateOrNull(String text) {
        try {
            return text == null || text.isBlank() ? null : LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
