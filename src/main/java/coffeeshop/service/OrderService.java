package coffeeshop.service;

import java.util.List;

import coffeeshop.data.ProductRepository;
import coffeeshop.data.SaleRepository;
import coffeeshop.domain.Product;
import coffeeshop.domain.Sale;
import coffeeshop.order.Order;

public class OrderService {

    private final ProductRepository products;
    private final SaleRepository sales;
    private final Order order = new Order();

    public OrderService(ProductRepository products, SaleRepository sales) {
        this.products = products;
        this.sales = sales;
    }

    public Order currentOrder() {
        return order;
    }

    public List<Product> listProducts() {
        return products.findAll();
    }

    public void addProduct(Product product) {
        if (product == null) {
            throw new ValidationException("Select a product first");
        }
        order.addProduct(product);
    }

    public void addProductById(String id) {
        if (id == null || id.isBlank()) {
            throw new ValidationException("Enter a product ID");
        }
        Product product = products.findById(id.trim())
                .orElseThrow(() -> new ValidationException("No product with ID " + id.trim()));
        order.addProduct(product);
    }

    public void changeQuantity(Product product, int delta) {
        if (product == null) {
            throw new ValidationException("Select a line in the cart first");
        }
        order.changeQuantity(product, delta);
    }

    public void removeLine(Product product) {
        if (product == null) {
            throw new ValidationException("Select a line in the cart first");
        }
        order.removeLine(product);
    }

    public void clear() {
        order.clear();
    }

    public void proceed() {
        order.proceed();
    }

    public void cancel() {
        order.cancel();
    }

    public Sale pay() {
        return order.pay(sales::save);
    }
}