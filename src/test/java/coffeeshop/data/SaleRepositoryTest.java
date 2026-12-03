package coffeeshop.data;

import static coffeeshop.data.StubDatabase.row;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import coffeeshop.domain.Sale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SaleRepositoryTest {

    private final LocalDate day = LocalDate.of(2026, 12, 1);
    private StubDatabase db;
    private SaleRepository repo;

    @BeforeEach
    void setUp() throws SQLException {
        db = new StubDatabase();
        repo = new SaleRepository(db.provider);
    }

    @Test
    void findAllReadsDatesWrittenByTheOriginalApp() throws SQLException {
        db.returnsRows(
                row("date", "01 Dec,2026", "orderNo", "OCF-77", "orderAmount", 640),
                row("date", "2026-11-30", "orderNo", "OCF-78", "orderAmount", 120));

        List<Sale> sales = repo.findAll();

        assertEquals("SELECT * FROM salesinfo", db.sql());
        assertEquals(List.of(new Sale(day, "OCF-77", 640), new Sale(day.minusDays(1), "OCF-78", 120)), sales);
    }

    @Test
    void saveWritesTheDateInTheOriginalFormat() throws SQLException {
        repo.save(new Sale(day, "OCF-1", 500));

        assertTrue(db.sql().startsWith("INSERT INTO salesinfo"));
        assertEquals(SaleRepository.formatDate(day), db.param(1));
        assertEquals("OCF-1", db.param(2));
        assertEquals(500, db.param(3));
    }

    @Test
    void countAndTotalReadTheNumber() throws SQLException {
        db.returnsNumber(870);
        assertEquals(870, repo.totalAmount());
        assertEquals("SELECT SUM(orderAmount) FROM salesinfo", db.sql());
    }

    @Test
    void emptyTableGivesZero() throws SQLException {
        db.returnsNumber(0); // SUM of no rows is NULL, which JDBC reads as 0
        assertEquals(0, repo.count());
    }

    @Test
    void unreadableDateBecomesDataAccessException() throws SQLException {
        db.returnsRows(row("date", "yesterday", "orderNo", "OCF-9", "orderAmount", 10));
        assertThrows(DataAccessException.class, () -> repo.findAll());
    }
}