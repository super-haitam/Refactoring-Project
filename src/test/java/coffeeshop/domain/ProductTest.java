package coffeeshop.domain;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ProductTest {

    @Test
    void keepsItsFields() {
        Product p = new Product(" P1 ", "Latte", 250, ProductType.COFFEE, new byte[] {1, 2});
        assertEquals("P1", p.getId());
        assertEquals("Latte", p.getName());
        assertEquals(250, p.getPrice());
        assertEquals(ProductType.COFFEE, p.getType());
        assertArrayEquals(new byte[] {1, 2}, p.getImageBytes());
        assertTrue(p.hasImage());
    }

    @Test
    void productWithoutImage() {
        Product p = new Product("P1", "Latte", 250, ProductType.COFFEE);
        assertNull(p.getImageBytes());
        assertFalse(p.hasImage());
    }

    @Test
    void imageBytesCannotBeChangedFromOutside() {
        byte[] bytes = {1, 2, 3};
        Product p = new Product("P1", "Latte", 250, ProductType.COFFEE, bytes);
        bytes[0] = 9;
        p.getImageBytes()[1] = 9;
        assertArrayEquals(new byte[] {1, 2, 3}, p.getImageBytes());
    }

    @Test
    void rejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new Product(" ", "Latte", 1, ProductType.COFFEE));
        assertThrows(IllegalArgumentException.class, () -> new Product("P1", null, 1, ProductType.COFFEE));
        assertThrows(IllegalArgumentException.class, () -> new Product("P1", "Latte", -1, ProductType.COFFEE));
        assertThrows(NullPointerException.class, () -> new Product("P1", "Latte", 1, null));
    }

    @Test
    void equalWhenSameId() {
        assertEquals(new Product("P1", "Latte", 250, ProductType.COFFEE),
                new Product("P1", "Old name", 100, ProductType.MUFFINS));
        assertEquals(new Product("P1", "Latte", 250, ProductType.COFFEE).hashCode(),
                new Product("P1", "Mocha", 300, ProductType.COFFEE).hashCode());
        assertNotEquals(new Product("P1", "Latte", 250, ProductType.COFFEE),
                new Product("P2", "Latte", 250, ProductType.COFFEE));
    }
}