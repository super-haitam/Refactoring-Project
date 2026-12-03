package coffeeshop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import coffeeshop.data.EmployeeRepository;
import coffeeshop.data.SaleRepository;
import coffeeshop.domain.Sale;

/** SalesService with stubbed SaleRepository and EmployeeRepository. */
class SalesServiceTest {

    private SaleRepository sales;
    private EmployeeRepository employees;
    private SalesService service;

    @BeforeEach
    void setUp() {
        sales = mock(SaleRepository.class);
        employees = mock(EmployeeRepository.class);
        service = new SalesService(sales, employees);
    }

    @Test
    void listSalesReturnsWhatTheRepositoryFinds() {
        List<Sale> all = List.of(new Sale(LocalDate.of(2026, 12, 1), "1001", 75));
        when(sales.findAll()).thenReturn(all);

        assertSame(all, service.listSales());
    }

    @Test
    void dashboardNumbersComeFromTheRepositories() {
        when(sales.count()).thenReturn(12);
        when(sales.totalAmount()).thenReturn(940);
        when(employees.count()).thenReturn(4);

        assertEquals(12, service.orderCount());
        assertEquals(940, service.totalRevenue());
        assertEquals(4, service.employeeCount());
    }

    @Test
    void emptyDatabaseGivesZeros() {
        // unstubbed methods answer 0
        assertEquals(0, service.orderCount());
        assertEquals(0, service.totalRevenue());
        assertEquals(0, service.employeeCount());
    }
}
