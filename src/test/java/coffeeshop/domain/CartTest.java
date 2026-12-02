package coffeeshop.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import javafx.collections.ListChangeListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CartTest {

    private final Product latte = new Product("P1", "Latte", 250, ProductType.COFFEE);
    private final Product muffin = new Product("P2", "Muffin", 120, ProductType.MUFFINS);
    private Cart cart;

    @BeforeEach
    void setUp() {
        cart = new Cart();
    }

    @Test
    void startsEmpty() {
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.total());
        assertEquals(0, cart.size());
    }

    @Test
    void addingTheSameProductTwiceIncreasesItsQuantity() {
        cart.add(latte);
        cart.add(muffin);
        cart.add(latte);

        assertEquals(2, cart.size());
        assertEquals(2, cart.lineFor(latte).orElseThrow().getQuantity());
        assertEquals(3, cart.itemCount());
        assertEquals(2 * 250 + 120, cart.total());
        assertEquals(latte, cart.getLines().get(0).getProduct(), "lines keep the order they were added in");
    }

    @Test
    void changeQuantityAddsAndSubtracts() {
        cart.add(latte);
        cart.changeQuantity(latte, +2);
        assertEquals(3, cart.lineFor(latte).orElseThrow().getQuantity());
        cart.changeQuantity(latte, -1);
        assertEquals(2, cart.lineFor(latte).orElseThrow().getQuantity());
        assertEquals(500, cart.total());
    }

    @Test
    void quantityDroppingToZeroRemovesTheLine() {
        cart.add(latte);
        cart.changeQuantity(latte, -1);
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.total());
    }

    @Test
    void removeDropsOnlyThatLine() {
        cart.add(latte);
        cart.add(muffin);
        cart.remove(latte);
        assertFalse(cart.lineFor(latte).isPresent());
        assertEquals(120, cart.total());
    }

    @Test
    void clearEmptiesTheCart() {
        cart.add(latte);
        cart.add(muffin);
        cart.clear();
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.total());
    }

    @Test
    void changingAProductThatIsNotInTheCartFails() {
        assertThrows(IllegalArgumentException.class, () -> cart.changeQuantity(latte, 1));
        assertThrows(IllegalArgumentException.class, () -> cart.remove(latte));
    }

    @Test
    void linesCannotBeChangedFromOutside() {
        cart.add(latte);
        assertThrows(UnsupportedOperationException.class, () -> cart.getLines().clear());
    }

    @Test
    void totalPropertyFollowsEveryChange() {
        List<Number> totals = new ArrayList<>();
        cart.totalProperty().addListener((obs, oldValue, newValue) -> totals.add(newValue));

        cart.add(latte);
        cart.add(latte);
        cart.changeQuantity(latte, -1);
        cart.clear();

        assertEquals(List.of(250, 500, 250, 0), totals);
    }

    @Test
    void linesListNotifiesWhenAQuantityChanges() {
        cart.add(latte);
        List<String> events = new ArrayList<>();
        cart.getLines().addListener((ListChangeListener<CartLine>) change -> {
            while (change.next()) {
                events.add(change.wasReplaced() ? "replaced" : change.wasAdded() ? "added" : "removed");
            }
        });

        cart.add(latte);
        cart.add(muffin);
        cart.remove(muffin);

        assertEquals(List.of("replaced", "added", "removed"), events);
    }
}