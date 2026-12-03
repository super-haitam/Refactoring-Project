package coffeeshop.data;

import static coffeeshop.data.StubDatabase.row;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.List;

import coffeeshop.domain.Product;
import coffeeshop.domain.ProductType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductRepositoryTest {

    private StubDatabase db;
    private ProductRepository repo;

    @BeforeEach
    void setUp() throws SQLException {
        db = new StubDatabase();
        repo = new ProductRepository(db.provider);
    }

    @Test
    void findAllMapsEveryRowToAProduct() throws SQLException {
        db.returnsRows(
                row("productID", "P1", "productName", "Latte", "productPrice", 250,
                        "ProductType", "Coffee", "ProductImage", new byte[] {1, 2}),
                row("productID", "P2", "productName", "Muffin", "productPrice", 120,
                        "ProductType", "Muffins", "ProductImage", null));

        List<Product> products = repo.findAll();

        assertEquals("SELECT * FROM allfoodmenu", db.sql());
        assertEquals(2, products.size());
        Product latte = products.get(0);
        assertEquals("P1", latte.getId());
        assertEquals("Latte", latte.getName());
        assertEquals(250, latte.getPrice());
        assertEquals(ProductType.COFFEE, latte.getType());
        assertArrayEquals(new byte[] {1, 2}, latte.getImageBytes());
        assertFalse(products.get(1).hasImage());
        db.verifyClosed();
    }

    @Test
    void findByIdBindsTheIdAsAParameter() throws SQLException {
        db.returnsRows(row("productID", "P1", "productName", "Latte", "productPrice", 250,
                "ProductType", "Coffee"));

        assertTrue(repo.findById("P1").isPresent());
        assertEquals("SELECT * FROM allfoodmenu WHERE productID = ?", db.sql());
        assertEquals("P1", db.param(1));
    }

    @Test
    void findByIdOfUnknownIdIsEmpty() {
        assertFalse(repo.findById("nope").isPresent());
    }

    @Test
    void saveSendsEveryFieldWithTheTypeAsItsLabel() throws SQLException {
        byte[] image = {7, 8, 9};
        repo.save(new Product("P1", "Latte", 250, ProductType.LIGHT_SNACKS, image));

        assertTrue(db.sql().startsWith("INSERT INTO allfoodmenu"));
        assertEquals("P1", db.param(1));
        assertEquals("Latte", db.param(2));
        assertEquals(250, db.param(3));
        assertEquals("Light Snacks", db.param(4));
        assertArrayEquals(image, (byte[]) db.param(5));
        db.verifyClosed();
    }

    @Test
    void deleteTellsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);
        assertTrue(repo.delete("P1"));
        assertEquals("DELETE FROM allfoodmenu WHERE productID = ?", db.sql());
        assertEquals("P1", db.param(1));
    }

    @Test
    void deleteOfUnknownIdReturnsFalse() throws SQLException {
        db.changesRows(0);
        assertFalse(repo.delete("nope"));
    }

    @Test
    void userInputIsNeverPutInsideTheSql() throws SQLException {
        // The old code built "... where productID='" + id + "'", open to SQL injection.
        repo.delete("x' OR '1'='1");
        assertFalse(db.sql().contains("OR"));
        assertEquals("x' OR '1'='1", db.param(1));
    }

    @Test
    void databaseErrorBecomesDataAccessException() throws SQLException {
        db.isDown();
        assertThrows(DataAccessException.class, () -> repo.findAll());
    }
}