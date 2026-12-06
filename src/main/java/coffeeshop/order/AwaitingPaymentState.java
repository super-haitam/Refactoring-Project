package coffeeshop.order;

import java.time.LocalDate;
import java.util.function.Consumer;

import coffeeshop.domain.Product;
import coffeeshop.domain.Sale;

public final class AwaitingPaymentState implements OrderState {

    static final AwaitingPaymentState INSTANCE = new AwaitingPaymentState();

    private AwaitingPaymentState() {
    }

    @Override
    public void addProduct(Order order, Product product) {
        throw locked(order);
    }

    @Override
    public void changeQuantity(Order order, Product product, int delta) {
        throw locked(order);
    }

    @Override
    public void removeLine(Order order, Product product) {
        throw locked(order);
    }

    @Override
    public void clear(Order order) {
        throw locked(order);
    }

    @Override
    public void proceed(Order order) {
        throw new IllegalStateException("Order " + order.getOrderNo() + " is already waiting for payment");
    }

    @Override
    public void cancel(Order order) {
        order.setOrderNo(null);
        order.setState(BuildingState.INSTANCE);
    }

    @Override
    public Sale pay(Order order, Consumer<Sale> recorder) {
        Sale sale = new Sale(LocalDate.now(), order.getOrderNo(), order.getTotal());
        recorder.accept(sale);
        order.getCart().clear();
        order.setOrderNo(null);
        order.setState(BuildingState.INSTANCE);
        return sale;
    }

    @Override
    public boolean canEdit() {
        return false;
    }

    @Override
    public boolean canPay() {
        return true;
    }

    @Override
    public String toString() {
        return "Awaiting payment";
    }

    private static IllegalStateException locked(Order order) {
        return new IllegalStateException("Order " + order.getOrderNo() + " is closed. Pay or cancel it first");
    }
}
