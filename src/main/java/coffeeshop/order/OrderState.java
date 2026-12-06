package coffeeshop.order;

import java.util.function.Consumer;

import coffeeshop.domain.Product;
import coffeeshop.domain.Sale;

public interface OrderState {

    void addProduct(Order order, Product product);

    void changeQuantity(Order order, Product product, int delta);

    void removeLine(Order order, Product product);

    void clear(Order order);

    void proceed(Order order);

    void cancel(Order order);

    Sale pay(Order order, Consumer<Sale> recorder);

    boolean canEdit();

    boolean canPay();
}
