package coffeeshop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import coffeeshop.data.EmployeeRepository;
import coffeeshop.domain.BloodGroup;
import coffeeshop.domain.Employee;
import coffeeshop.domain.EmployeeCategory;

/** EmployeeService with a stubbed EmployeeRepository. */
class EmployeeServiceTest {

    private static final LocalDate JOINED = LocalDate.of(2025, 3, 14);

    private EmployeeRepository employees;
    private EmployeeService service;

    @BeforeEach
    void setUp() {
        employees = mock(EmployeeRepository.class);
        service = new EmployeeService(employees);
    }

    @Test
    void makeIdFollowsTheOriginalRule() {
        assertEquals("CF-Sarah-0612", EmployeeService.makeId("Sarah Benali", "0612345678"));
    }

    @Test
    void makeIdWorksWithShortNameAndPhone() {
        assertEquals("CF-Al-06", EmployeeService.makeId(" Al ", "06"));
    }

    @Test
    void addEmployeeBuildsAndSavesIt() {
        Employee e = service.addEmployee("Sarah Benali", "s@x.com", "0612345678", "12 Main St",
                EmployeeCategory.COOK, BloodGroup.O_POSITIVE, JOINED);

        verify(employees).save(e);
        assertEquals("CF-Sarah-0612", e.getId());
        assertEquals("Sarah Benali", e.getName());
        assertEquals(EmployeeCategory.COOK, e.getCategory());
        assertEquals(BloodGroup.O_POSITIVE, e.getBloodGroup());
        assertEquals(JOINED, e.getJoiningDate());
    }

    @Test
    void addEmployeeWithUsedIdIsRefused() {
        Employee existing = Employee.builder().id("CF-Sarah-0612").name("Sarah").build();
        when(employees.findAll()).thenReturn(List.of(existing));

        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.addEmployee("Sarah Benali", "", "0612345678", "",
                        EmployeeCategory.COOK, BloodGroup.O_POSITIVE, JOINED));

        assertEquals("An employee with ID CF-Sarah-0612 already exists", ex.getMessage());
        verify(employees, never()).save(any());
    }

    @Test
    void addEmployeeWithMissingFieldIsRefused() {
        assertThrows(ValidationException.class, () -> service.addEmployee("", "", "0612", "",
                EmployeeCategory.COOK, BloodGroup.O_POSITIVE, JOINED));
        assertThrows(ValidationException.class, () -> service.addEmployee("Sara", "", "0612", "",
                null, BloodGroup.O_POSITIVE, JOINED));
        assertThrows(ValidationException.class, () -> service.addEmployee("Sara", "", "0612", "",
                EmployeeCategory.COOK, BloodGroup.O_POSITIVE, null));
        verify(employees, never()).save(any());
    }

    @Test
    void listEmployeesReturnsWhatTheRepositoryFinds() {
        List<Employee> all = List.of(Employee.builder().id("E1").name("Sara").build());
        when(employees.findAll()).thenReturn(all);

        assertSame(all, service.listEmployees());
    }

    @Test
    void deleteEmployeeRemovesIt() {
        when(employees.delete("E1")).thenReturn(true);

        service.deleteEmployee(" E1 ");

        verify(employees).delete("E1");
    }

    @Test
    void deleteUnknownEmployeeIsRefused() {
        when(employees.delete("E9")).thenReturn(false);

        assertThrows(ValidationException.class, () -> service.deleteEmployee("E9"));
    }
}
