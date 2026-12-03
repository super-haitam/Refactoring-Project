package coffeeshop.service;

import java.util.List;

import coffeeshop.data.ProductRepository;
import coffeeshop.data.SaleRepository;
import coffeeshop.domain.Product;
import coffeeshop.domain.Sale;
import coffeeshop.order.Order;

/**
 * Facade for taking an order. The controller calls one method per button; this class finds
 * products, passes the action to the {@link Order} (whose state decides if it is allowed)
 * and saves the sale. It replaces the SQL on the {@code orderinfo} table in the old controller:
 * the cart now lives in memory.
 *
 * <p>Refused actions throw {@link IllegalStateException} (from the state) or
 * {@link ValidationException} (bad input); both messages can be shown to the user as they are.
 */
public class OrderService {

    private final ProductRepository products;
    private final SaleRepository sales;
    private final Order order = new Order();

    public OrderService(ProductRepository products, SaleRepository sales) {
        this.products = products;
        this.sales = sales;
    }

    /** The order on the till. The same object for the whole session, so the view binds its cart once. */
    public Order currentOrder() {
        return order;
    }

    /** The menu shown next to the cart. */
    public List<Product> listProducts() {
        return products.findAll();
    }

    /** Add button with a row selected in the menu table. */
    public void addProduct(Product product) {
        if (product == null) {
            throw new ValidationException("Select a product first");
        }
        order.addProduct(product);
    }

    /** Add button with a product ID typed in the text field. */
    public void addProductById(String id) {
        if (id == null || id.isBlank()) {
            throw new ValidationException("Enter a product ID");
        }
        Product product = products.findById(id.trim())
                .orElseThrow(() -> new ValidationException("No product with ID " + id.trim()));
        order.addProduct(product);
    }

    /** The + (delta 1) and - (delta -1) buttons. */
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

    /** Remove and Clear buttons. */
    public void clear() {
        order.clear();
    }

    /** Proceed button: the order gets its number; read it with {@code currentOrder().getOrderNo()}. */
    public void proceed() {
        order.proceed();
    }

    public void cancel() {
        order.cancel();
    }

    /** Pay button: saves the sale in {@code salesinfo} and starts a new empty order. */
    public Sale pay() {
        return order.pay(sales::save);
    }
}