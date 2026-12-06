package coffeeshop.view;

import coffeeshop.domain.Product;
import coffeeshop.image.StoredImageAdapter;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.image.ImageView;

final class ProductImageCell extends TableCell<Product, Product> {

    private static final double WIDTH = 150;
    private static final double HEIGHT = 100;

    private final ImageView view = new ImageView();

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