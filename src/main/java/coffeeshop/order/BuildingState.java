package coffeeshop.order;

import java.util.Random;
import java.util.function.Consumer;

import coffeeshop.domain.Product;
import coffeeshop.domain.Sale;

/**
 * State pattern, a <b>Concrete State</b>: the order is being built. The cart can be changed
 * freely; Proceed closes it; Pay is refused because there is no order number or total yet.
 */
public final class BuildingState implements OrderState {

    /** The state has no fields, so one shared object is enough. */
    static final BuildingState INSTANCE = new BuildingState();

    private static final Random RANDOM = new Random();

    private BuildingState() {
    }

    @Override
    public void addProduct(Order order, Product product) {
        order.getCart().add(product);
    }

    @Override
    public void changeQuantity(Order order, Product product, int delta) {
        order.getCart().changeQuantity(product, delta);
    }

    @Override
    public void removeLine(Order order, Product product) {
        order.getCart().remove(product);
    }

    @Override
    public void clear(Order order) {
        order.getCart().clear();
    }

    /** Gives the order its number ("OCF-" + random number below 1000, as in the original). */
    @Override
    public void proceed(Order order) {
        if (order.getCart().isEmpty()) {
            throw new IllegalStateException("The cart is empty");
        }
        order.setOrderNo("OCF-" + RANDOM.nextInt(1000));
        order.setState(AwaitingPaymentState.INSTANCE);
    }

    /** Nothing to go back from: same as Clear. */
    @Override
    public void cancel(Order order) {
        order.getCart().clear();
    }

    @Override
    public Sale pay(Order order, Consumer<Sale> recorder) {
        throw new IllegalStateException("Press Proceed first");
    }

    @Override
    public boolean canEdit() {
        return true;
    }

    @Override
    public boolean canPay() {
        return false;
    }

    @Override
    public String toString() {
        return "Building";
    }
}
