package coffeeshop.order;

import java.util.function.Consumer;

import coffeeshop.domain.Cart;
import coffeeshop.domain.Product;
import coffeeshop.domain.Sale;

public final class Order {

    private final Cart cart = new Cart();
    private OrderState state = BuildingState.INSTANCE;
    private String orderNo;

    // ---- actions: each one is delegated to the current state ----

    public void addProduct(Product product) {
        state.addProduct(this, product);
    }

    public void changeQuantity(Product product, int delta) {
        state.changeQuantity(this, product, delta);
    }

    public void removeLine(Product product) {
        state.removeLine(this, product);
    }

    public void clear() {
        state.clear(this);
    }

    public void proceed() {
        state.proceed(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public Sale pay(Consumer<Sale> recorder) {
        return state.pay(this, recorder);
    }

    // ---- read-only information for the view ----

    public Cart getCart() {
        return cart;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public int getTotal() {
        return cart.total();
    }

    public boolean canEdit() {
        return state.canEdit();
    }

    public boolean canPay() {
        return state.canPay();
    }

    public OrderState getState() {
        return state;
    }

    // ---- used only by the state classes (package-private) ----

    void setState(OrderState newState) {
        state = newState;
    }

    void setOrderNo(String number) {
        orderNo = number;
    }
}
