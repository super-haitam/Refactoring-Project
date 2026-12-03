package coffeeshop.order;

import java.util.function.Consumer;

import coffeeshop.domain.Cart;
import coffeeshop.domain.Product;
import coffeeshop.domain.Sale;

/**
 * State pattern, the <b>Context</b>: the order on the till. It holds the cart, the order
 * number and its current {@link OrderState}, and passes every action to that state.
 *
 * <p>So {@code Order} itself has no {@code if (proceeded)} checks: what an action does
 * depends only on which state object is in {@link #state}.
 */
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

    /**
     * @param recorder saves the sale (the service passes {@code saleRepository::save}).
     *                 If it throws, the order stays waiting for payment, so Pay can be retried.
     */
    public Sale pay(Consumer<Sale> recorder) {
        return state.pay(this, recorder);
    }

    // ---- read-only information for the view ----

    /** The cart. Its lines and total are observable, so the view binds them once. */
    public Cart getCart() {
        return cart;
    }

    /** The order number given at Proceed, or {@code null} before Proceed. */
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

    /** The current state, for tests and the report. */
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
