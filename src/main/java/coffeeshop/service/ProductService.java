package coffeeshop.service;

import java.util.List;
import coffeeshop.data.ProductRepository;
import coffeeshop.domain.Product;
import coffeeshop.domain.ProductType;


public class ProductService {
    private final ProductRepository products;
    public ProductService(ProductRepository products) {
        this.products = products;
    }
    public List<Product> listProducts() {
        return products.findAll();
    }
    public Product addProduct(String id, String name, String priceText, ProductType type, byte[] imageBytes) {
        validate(id, name, priceText, type, imageBytes);
        if (products.findById(id.trim()).isPresent()) {
            throw new ValidationException("A product with this ID already exists");
        }
        Product product = new Product(id, name, Integer.parseInt(priceText.trim()), type, imageBytes);
        products.save(product);
        return product;
    }

    /**
     * Deletes the product with this ID.
     *
     * @throws ValidationException if no ID is given or no product has it
     */
    public void deleteProduct(String id) {
        InputChecks.requireFilled("Select a product to delete", id);
        if (!products.delete(id.trim())) {
            throw new ValidationException("No product with ID " + id);
        }
    }
    private static void validate(String id, String name, String priceText, ProductType type, byte[] imageBytes) {
        InputChecks.requireFilled(AuthService.FILL_ALL, id, name, priceText);
        InputChecks.requireChosen(AuthService.FILL_ALL, type);
        if (!priceText.trim().matches("\\d{1,9}")) {
            throw new ValidationException("Price must be a whole number");
        }
        if (imageBytes == null || imageBytes.length == 0) {
            throw new ValidationException("Choose an image");
        }
    }
}