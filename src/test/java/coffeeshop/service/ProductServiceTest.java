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
import org.mockito.ArgumentCaptor;

import coffeeshop.data.ProductRepository;
import coffeeshop.domain.Product;
import coffeeshop.domain.ProductType;

/** ProductService with a stubbed ProductRepository. */
class ProductServiceTest {

    private static final byte[] IMAGE = {1, 2, 3};

    private ProductRepository products;
    private ProductService service;

    @BeforeEach
    void setUp() {
        products = mock(ProductRepository.class);
        service = new ProductService(products);
    }

    @Test
    void listProductsReturnsWhatTheRepositoryFinds() {
        List<Product> menu = List.of(new Product("P1", "Latte", 25, ProductType.COFFEE));
        when(products.findAll()).thenReturn(menu);

        assertSame(menu, service.listProducts());
    }

    @Test
    void addProductSavesAProductWithTheParsedPrice() {
        Product added = service.addProduct("P1", "Latte", " 25 ", ProductType.COFFEE, IMAGE);

        var saved = ArgumentCaptor.forClass(Product.class);
        verify(products).save(saved.capture());
        assertEquals("P1", saved.getValue().getId());
        assertEquals("Latte", saved.getValue().getName());
        assertEquals(25, saved.getValue().getPrice());
        assertEquals(ProductType.COFFEE, saved.getValue().getType());
        assertSame(saved.getValue(), added);
    }

    @Test
    void addProductWithUsedIdIsRefused() {
        when(products.findById("P1")).thenReturn(Optional.of(new Product("P1", "Old", 10, ProductType.COFFEE)));

        assertMessage("A product with this ID already exists",
                () -> service.addProduct("P1", "Latte", "25", ProductType.COFFEE, IMAGE));
        verify(products, never()).save(any());
    }

    @Test
    void addProductChecksEveryField() {
        assertMessage(AuthService.FILL_ALL, () -> service.addProduct("", "Latte", "25", ProductType.COFFEE, IMAGE));
        assertMessage(AuthService.FILL_ALL, () -> service.addProduct("P1", "Latte", "25", null, IMAGE));
        assertMessage("Price must be a whole number",
                () -> service.addProduct("P1", "Latte", "2.5", ProductType.COFFEE, IMAGE));
        assertMessage("Price must be a whole number",
                () -> service.addProduct("P1", "Latte", "-3", ProductType.COFFEE, IMAGE));
        assertMessage("Choose an image", () -> service.addProduct("P1", "Latte", "25", ProductType.COFFEE, null));
        assertMessage("Choose an image",
                () -> service.addProduct("P1", "Latte", "25", ProductType.COFFEE, new byte[0]));
        verify(products, never()).save(any());
    }

    @Test
    void deleteProductRemovesIt() {
        when(products.delete("P1")).thenReturn(true);

        service.deleteProduct(" P1 ");

        verify(products).delete("P1");
    }

    @Test
    void deleteUnknownProductIsRefused() {
        when(products.delete("P9")).thenReturn(false);

        assertMessage("No product with ID P9", () -> service.deleteProduct("P9"));
    }

    @Test
    void deleteWithoutSelectionIsRefused() {
        assertMessage("Select a product to delete", () -> service.deleteProduct(null));
    }

    private static void assertMessage(String expected, Runnable action) {
        assertEquals(expected, assertThrows(ValidationException.class, action::run).getMessage());
    }
}
