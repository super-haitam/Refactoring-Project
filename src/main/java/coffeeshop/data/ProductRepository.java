package coffeeshop.data;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import coffeeshop.domain.Product;
import coffeeshop.domain.ProductType;


public class ProductRepository extends JdbcRepository<Product> {
    public ProductRepository(ConnectionProvider db) {
        super(db);
    }
    public List<Product> findAll() {
        return query("SELECT * FROM allfoodmenu");
    }
    public Optional<Product> findById(String id) {
        return queryOne("SELECT * FROM allfoodmenu WHERE productID = ?", id);
    }
    public void save(Product p) {
        update("INSERT INTO allfoodmenu (productID, productName, productPrice, ProductType, ProductImage)"
                        + " VALUES (?, ?, ?, ?, ?)",
                p.getId(), p.getName(), p.getPrice(), p.getType().label(), p.getImageBytes());
    }
    public boolean delete(String id) {
        return update("DELETE FROM allfoodmenu WHERE productID = ?", id) > 0;
    }
    @Override
    protected Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getString("productID"),
                rs.getString("productName"),
                rs.getInt("productPrice"),
                ProductType.fromLabel(rs.getString("ProductType")),
                rs.getBytes("ProductImage"));
    }
}