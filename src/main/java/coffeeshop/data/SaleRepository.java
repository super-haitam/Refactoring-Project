package coffeeshop.data;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import coffeeshop.domain.Sale;

public class SaleRepository extends JdbcRepository<Sale> {
    private static final String DATE_PATTERN = "dd MMM,yyyy";
    public SaleRepository(ConnectionProvider db) {
        super(db);
    }
    public List<Sale> findAll() {
        return query("SELECT * FROM salesinfo");
    }
    public void save(Sale sale) {
        update("INSERT INTO salesinfo (date, orderNo, orderAmount) VALUES (?, ?, ?)",
                formatDate(sale.getDate()), sale.getOrderNo(), sale.getAmount());
    }
    public int count() {
        return queryInt("SELECT COUNT(orderNo) FROM salesinfo");
    }
    public int totalAmount() {
        return queryInt("SELECT SUM(orderAmount) FROM salesinfo");
    }
    @Override
    protected Sale mapRow(ResultSet rs) throws SQLException {
        return new Sale(parseDate(rs.getString("date")), rs.getString("orderNo"), rs.getInt("orderAmount"));
    }
    //Handle the switch from Java(LocalDate) -> db(text)
    static String formatDate(LocalDate date) {
        return DateTimeFormatter.ofPattern(DATE_PATTERN, Locale.getDefault()).format(date);
    }
    //Handle the switch from db(text) -> Java(LocalDate)
    static LocalDate parseDate(String text) throws SQLException {
        String value = text == null ? "" : text.trim();
        for (DateTimeFormatter f : List.of(
                DateTimeFormatter.ofPattern(DATE_PATTERN, Locale.getDefault()),
                DateTimeFormatter.ofPattern(DATE_PATTERN, Locale.ENGLISH),
                DateTimeFormatter.ISO_LOCAL_DATE)) {
            try {
                return LocalDate.parse(value, f);
            } catch (DateTimeParseException ignored) {
                // try the next format
            }
        }
        throw new SQLException("Unreadable sale date: '" + text + "'");
    }
}
