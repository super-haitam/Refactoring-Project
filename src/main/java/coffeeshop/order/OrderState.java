package coffeeshop.order;

import java.util.function.Consumer;

import coffeeshop.domain.Product;
import coffeeshop.domain.Sale;

/**
 * State pattern, the <b>State</b> interface: everything a user can do to an {@link Order}.
 * Each state class answers differently: it does the action, or refuses it with an
 * {@link IllegalStateException} whose message can be shown to the user as it is.
 *
 * <p>The {@code Order} is passed in, so one state object needs no fields and works for any order.
 */
public interface OrderState {

    /** Adds one of {@code product} to the cart (Add button, or Add by ID). */
    void addProduct(Order order, Product product);

    /** Changes the quantity of a line by {@code delta} (the + and - buttons). */
    void changeQuantity(Order order, Product product, int delta);

    /** Removes one line from the cart. */
    void removeLine(Order order, Product product);

    /** Empties the cart (Remove and Clear buttons). */
    void clear(Order order);

    /** Closes the order for editing: gives it a number and fixes its total (Proceed button). */
    void proceed(Order order);

    /** Goes back from Proceed, keeping the cart (Cancel). */
    void cancel(Order order);

    /**
     * Pays the order (Pay button): builds the {@link Sale}, hands it to {@code recorder} to be
     * saved, then starts a new empty order.
     */
    Sale pay(Order order, Consumer<Sale> recorder);

    /** True if the cart can be changed: the view enables or disables its buttons with it. */
    boolean canEdit();

    /** True if Pay is allowed. */
    boolean canPay();
}
