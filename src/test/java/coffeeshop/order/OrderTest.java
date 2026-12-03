package coffeeshop.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import coffeeshop.domain.Product;
import coffeeshop.domain.ProductType;
import coffeeshop.domain.Sale;

/** The order's life cycle, without a database or a window. */
class OrderTest {

    private final Product latte = new Product("P1", "Latte", 25, ProductType.COFFEE);
    private final Product muffin = new Product("P2", "Muffin", 15, ProductType.MUFFINS);
    private final Order order = new Order();
    private final List<Sale> saved = new ArrayList<>();

    @Test
    void newOrderIsBuilding() {
        assertSame(BuildingState.INSTANCE, order.getState());
        assertTrue(order.canEdit());
        assertFalse(order.canPay());
    }

    @Test
    void proceedGivesANumberAndLocksTheCart() {
        order.addProduct(latte);
        order.addProduct(latte);
        order.proceed();

        assertSame(AwaitingPaymentState.INSTANCE, order.getState());
        assertTrue(order.getOrderNo().matches("OCF-\\d{1,3}"));
        assertEquals(50, order.getTotal());
        assertThrows(IllegalStateException.class, () -> order.addProduct(muffin));
        assertThrows(IllegalStateException.class, () -> order.changeQuantity(latte, 1));
        assertThrows(IllegalStateException.class, order::clear);
        assertEquals(50, order.getTotal());
    }

    @Test
    void payBeforeProceedIsRefused() {
        order.addProduct(latte);
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> order.pay(saved::add));
        assertEquals("Press Proceed first", e.getMessage());
        assertTrue(saved.isEmpty());
    }

    @Test
    void emptyCartCannotProceed() {
        assertThrows(IllegalStateException.class, order::proceed);
    }

    @Test
    void payRecordsTheSaleAndStartsAgain() {
        order.addProduct(latte);
        order.addProduct(muffin);
        order.proceed();
        String number = order.getOrderNo();

        Sale sale = order.pay(saved::add);

        assertEquals(List.of(sale), saved);
        assertEquals(number, sale.getOrderNo());
        assertEquals(40, sale.getAmount());
        assertEquals(LocalDate.now(), sale.getDate());
        assertSame(BuildingState.INSTANCE, order.getState());
        assertTrue(order.getCart().isEmpty());
        assertNull(order.getOrderNo());
    }

    @Test
    void payTwiceIsRefused() {
        order.addProduct(latte);
        order.proceed();
        order.pay(saved::add);
        assertThrows(IllegalStateException.class, () -> order.pay(saved::add));
        assertEquals(1, saved.size());
    }

    @Test
    void failedSaveKeepsTheOrderWaiting() {
        order.addProduct(latte);
        order.proceed();
        assertThrows(RuntimeException.class, () -> order.pay(s -> {
            throw new RuntimeException("database down");
        }));
        assertSame(AwaitingPaymentState.INSTANCE, order.getState());
        assertEquals(25, order.getTotal());
    }

    @Test
    void cancelGoesBackWithTheSameCart() {
        order.addProduct(latte);
        order.proceed();
        order.cancel();

        assertSame(BuildingState.INSTANCE, order.getState());
        assertNull(order.getOrderNo());
        assertEquals(25, order.getTotal());
        order.addProduct(muffin);
        assertEquals(40, order.getTotal());
    }
}