package coffeeshop.service;

import java.time.LocalDate;
import java.util.List;
import coffeeshop.data.EmployeeRepository;
import coffeeshop.domain.BloodGroup;
import coffeeshop.domain.Employee;
import coffeeshop.domain.EmployeeCategory;


public class EmployeeService {
    static final EmployeeCategory SIGN_UP_CATEGORY = EmployeeCategory.ATTENDANT;

    private final EmployeeRepository employees;
    public EmployeeService(EmployeeRepository employees) {
        this.employees = employees;
    }
    public List<Employee> listEmployees() {
        return employees.findAll();
    }

    public Employee addEmployee(String name, String email, String phone, String address,
                                EmployeeCategory category, BloodGroup bloodGroup, LocalDate joiningDate) {
        InputChecks.requireFilled(AuthService.FILL_ALL, name, phone);
        InputChecks.requireChosen(AuthService.FILL_ALL, category, bloodGroup, joiningDate);
        Employee employee = Employee.builder()
                .id(makeId(name, phone))
                .name(name)
                .email(email)
                .phone(phone)
                .address(address)
                .category(category)
                .bloodGroup(bloodGroup)
                .joiningDate(joiningDate)
                .build();
        if (employees.findAll().contains(employee)) {
            throw new ValidationException("An employee with ID " + employee.getId() + " already exists");
        }
        employees.save(employee);
        return employee;
    }

    public Employee registerSignedUpEmployee(String name, String email, String phone) {
        String id = makeId(name, phone);
        for (Employee existing : employees.findAll()) {
            if (existing.getId().equals(id)) {
                return existing;
            }
        }
        Employee employee = Employee.builder()
                .id(id)
                .name(name.trim())
                .email(email)
                .phone(phone)
                .address("")
                .category(SIGN_UP_CATEGORY)
                .joiningDate(LocalDate.now())
                .build();
        employees.save(employee);
        return employee;
    }

    public void deleteEmployee(String id) {
        InputChecks.requireFilled("Select an employee to delete", id);
        if (!employees.delete(id.trim())) {
            throw new ValidationException("No employee with ID " + id);
        }
    }

    static String makeId(String name, String phone) {
        String n = name.trim();
        String p = phone.trim();
        return "CF-" + n.substring(0, Math.min(5, n.length())) + "-" + p.substring(0, Math.min(4, p.length()));
    }
}