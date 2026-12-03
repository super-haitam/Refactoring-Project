package coffeeshop.view;

import coffeeshop.domain.Product;
import coffeeshop.image.StoredImageAdapter;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.image.ImageView;

/**
 * Table cell that shows a product's picture, through the image Adapter. Used by the order
 * and food menu tables. A product with no picture gets the placeholder instead of an error.
 */
final class ProductImageCell extends TableCell<Product, Product> {

    private static final double WIDTH = 150;
    private static final double HEIGHT = 100;

    private final ImageView view = new ImageView();

    /** Makes column show the picture of each row's product. */
    static void install(TableColumn<Product, Product> column) {
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        column.setCellFactory(c -> new ProductImageCell());
    }

    @Override
    protected void updateItem(Product product, boolean empty) {
        super.updateItem(product, empty);
        if (empty || product == null) {
            setGraphic(null);
        } else {
            view.setImage(new StoredImageAdapter(product.getImageBytes()).toFxImage(WIDTH, HEIGHT));
            setGraphic(view);
        }
    }
}