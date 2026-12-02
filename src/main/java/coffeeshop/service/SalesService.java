package coffeeshop.service;

import java.util.List;

import coffeeshop.data.EmployeeRepository;
import coffeeshop.data.SaleRepository;
import coffeeshop.domain.Sale;


public class SalesService {
    private final SaleRepository sales;
    private final EmployeeRepository employees;
    public SalesService(SaleRepository sales, EmployeeRepository employees) {
        this.sales = sales;
        this.employees = employees;
    }
    public List<Sale> listSales() {
        return sales.findAll();
    }
    public int orderCount() {
        return sales.count();
    }
    public int totalRevenue() {
        return sales.totalAmount();
    }
    public int employeeCount() {
        return employees.count();
    }
}
