package coffeeshop.data;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import coffeeshop.domain.BloodGroup;
import coffeeshop.domain.Employee;
import coffeeshop.domain.EmployeeCategory;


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
    public int count() {
        return queryInt("SELECT COUNT(*) FROM allemployeeinfo");
    }
    @Override
    protected Employee mapRow(ResultSet rs) throws SQLException {
        // TODO : Using builder
        return null;
    }
}
