package coffeeshop.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CartLineTest {

    private final Product latte = new Product("P1", "Latte", 250, ProductType.COFFEE);

    @Test
    void subtotalIsUnitPriceTimesQuantity() {
        CartLine line = new CartLine(latte, 3);
        assertEquals(750, line.subtotal());
        assertEquals(750, line.getSubtotal());
        assertEquals(250, line.getUnitPrice());
        assertEquals("P1", line.getProductId());
        assertEquals("Latte", line.getProductName());
    }

    @Test
    void withQuantityReturnsANewLine() {
        CartLine line = new CartLine(latte, 1);
        CartLine changed = line.withQuantity(4);
        assertEquals(1, line.getQuantity());
        assertEquals(4, changed.getQuantity());
        assertEquals(latte, changed.getProduct());
    }

    @Test
    void quantityMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new CartLine(latte, 0));
        assertThrows(NullPointerException.class, () -> new CartLine(null, 1));
    }
}