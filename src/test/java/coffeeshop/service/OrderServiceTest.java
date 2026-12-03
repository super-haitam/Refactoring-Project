package coffeeshop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import coffeeshop.data.ProductRepository;
import coffeeshop.data.SaleRepository;
import coffeeshop.domain.Product;
import coffeeshop.domain.ProductType;
import coffeeshop.domain.Sale;

/**
 * OrderService with stubbed ProductRepository and SaleRepository. The real Order (State
 * pattern) is used, so these tests also check that the facade and the states work together.
 */
class OrderServiceTest {

    private final Product latte = new Product("P1", "Latte", 25, ProductType.COFFEE);
    private final Product muffin = new Product("P2", "Muffin", 15, ProductType.MUFFINS);

    private ProductRepository products;
    private SaleRepository sales;
    private OrderService service;

    @BeforeEach
    void setUp() {
        products = mock(ProductRepository.class);
        sales = mock(SaleRepository.class);
        service = new OrderService(products, sales);
    }

    @Test
    void listProductsReturnsTheMenu() {
        List<Product> menu = List.of(latte, muffin);
        when(products.findAll()).thenReturn(menu);

        assertSame(menu, service.listProducts());
    }

    @Test
    void currentOrderIsAlwaysTheSameObject() {
        assertSame(service.currentOrder(), service.currentOrder());
    }

    @Test
    void addByIdLooksTheProductUp() {
        when(products.findById("P1")).thenReturn(Optional.of(latte));

        service.addProductById(" P1 ");
        service.proceed();
        Sale sale = service.pay();

        assertEquals(25, sale.getAmount());
    }

    @Test
    void addByUnknownIdIsRefused() {
        // the stub answers Optional.empty() by default
        assertMessage("No product with ID P9", () -> service.addProductById("P9"));
    }

    @Test
    void addWithoutSelectionOrIdIsRefused() {
        assertMessage("Select a product first", () -> service.addProduct(null));
        assertMessage("Enter a product ID", () -> service.addProductById("  "));
        assertMessage("Select a line in the cart first", () -> service.changeQuantity(null, 1));
        assertMessage("Select a line in the cart first", () -> service.removeLine(null));
    }

    @Test
    void payAfterProceedSavesTheSaleWithTheCartTotal() {
        service.addProduct(latte);
        service.addProduct(latte);
        service.addProduct(muffin);
        service.proceed();

        Sale sale = service.pay();

        verify(sales).save(sale);
        assertEquals(25 + 25 + 15, sale.getAmount());
    }

    @Test
    void quantityChangesAreInTheTotal() {
        service.addProduct(latte);
        service.changeQuantity(latte, +1);   // 2 lattes
        service.addProduct(muffin);
        service.removeLine(muffin);          // muffin gone
        service.proceed();

        assertEquals(50, service.pay().getAmount());
    }

    @Test
    void payBeforeProceedIsRefusedAndNothingIsSaved() {
        service.addProduct(latte);

        assertThrows(IllegalStateException.class, () -> service.pay());
        verify(sales, never()).save(any());
    }

    @Test
    void afterPayANewOrderCanStart() {
        service.addProduct(latte);
        service.proceed();
        service.pay();

        service.addProduct(muffin);
        service.proceed();

        assertEquals(15, service.pay().getAmount());
    }

    private static void assertMessage(String expected, Runnable action) {
        assertEquals(expected, assertThrows(ValidationException.class, action::run).getMessage());
    }
}
