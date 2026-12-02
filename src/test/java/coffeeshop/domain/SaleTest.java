package coffeeshop.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class SaleTest {

    private final LocalDate day = LocalDate.of(2026, 12, 1);

    @Test
    void keepsItsFields() {
        Sale sale = new Sale(day, "OCF-42", 870);
        assertEquals(day, sale.getDate());
        assertEquals("OCF-42", sale.getOrderNo());
        assertEquals(870, sale.getAmount());
    }

    @Test
    void equalWhenAllFieldsMatch() {
        assertEquals(new Sale(day, "OCF-42", 870), new Sale(day, "OCF-42", 870));
        assertEquals(new Sale(day, "OCF-42", 870).hashCode(), new Sale(day, "OCF-42", 870).hashCode());
    }

    @Test
    void rejectsInvalidValues() {
        assertThrows(NullPointerException.class, () -> new Sale(null, "OCF-1", 10));
        assertThrows(IllegalArgumentException.class, () -> new Sale(day, "", 10));
        assertThrows(IllegalArgumentException.class, () -> new Sale(day, "OCF-1", -5));
    }
}