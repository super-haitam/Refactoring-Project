package coffeeshop.view;

import java.util.List;

import coffeeshop.controller.AppController;
import coffeeshop.domain.Cart;
import coffeeshop.domain.CartLine;
import coffeeshop.domain.Product;
import coffeeshop.image.StoredImageAdapter;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;

/**
 * View for order.fxml: the menu on the left, the cart on the right.
 * Every button calls AppController; the cart table and the total are bound to the
 * Cart of the current order, so they update by themselves.
 */
public class OrderView {

    private static final double IMAGE_WIDTH = 150;
    private static final double IMAGE_HEIGHT = 100;

    private final AppController app;

    @FXML
    private Label date;
    @FXML
    private Label time;
    @FXML
    private TableView<Product> MenuTable;
    @FXML
    private TableColumn<Product, String> colID;
    @FXML
    private TableColumn<Product, String> colName;
    @FXML
    private TableColumn<Product, Product> colImage;
    @FXML
    private TableColumn<Product, Integer> colPrice;
    @FXML
    private TextField productID;
    @FXML
    private TableView<CartLine> cartTable;
    @FXML
    private TableColumn<CartLine, String> colOrderID;
    @FXML
    private TableColumn<CartLine, String> colOrderName;
    @FXML
    private TableColumn<CartLine, Integer> colOrderQuantity;
    @FXML
    private TableColumn<CartLine, Integer> colOrderPrice;
    @FXML
    private Label orderNo;
    @FXML
    private Label totalAmount;

    public OrderView(AppController app) {
        this.app = app;
    }

    @FXML
    private void initialize() {
        Clock.start(date, time);

        MenuTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        colID.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colImage.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        colImage.setCellFactory(column -> new ProductImageCell());

        colOrderID.setCellValueFactory(new PropertyValueFactory<>("productId"));
        colOrderName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colOrderQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colOrderPrice.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        app.loadOrderScreen(this);
    }

    // ---- buttons: one line each ----

    @FXML
    private void addButtonAction() {
        app.addToOrder(this);
    }

    @FXML
    private void increaseButtonAction() {
        app.changeQuantity(this, +1);
    }

    @FXML
    private void decreaseButotnAction() {
        app.changeQuantity(this, -1);
    }

    @FXML
    private void removeButtonAction() {
        app.removeFromOrder(this);
    }

    @FXML
    private void clearButtonAction() {
        app.clearOrder(this);
    }

    @FXML
    private void proceedButtonAction() {
        app.proceed(this);
    }

    @FXML
    private void payButtonAction() {
        app.pay(this);
    }

    // ---- what AppController reads ----

    /** The ID typed in the text field ("" if none). */
    public String getTypedProductId() {
        return productID.getText();
    }

    public List<Product> getSelectedMenuProducts() {
        return List.copyOf(MenuTable.getSelectionModel().getSelectedItems());
    }

    /** The product of the selected cart line, or null. */
    public Product getSelectedCartProduct() {
        CartLine line = cartTable.getSelectionModel().getSelectedItem();
        return line == null ? null : line.getProduct();
    }

    // ---- what AppController shows ----

    public void showMenu(List<Product> products) {
        MenuTable.getItems().setAll(products);
    }

    /** Binds the cart table and the total to the order's cart, once. */
    public void showCart(Cart cart) {
        cartTable.setItems(cart.getLines());
        totalAmount.textProperty().bind(cart.totalProperty().asString());
    }

    /** The order number after Proceed, empty while the order is being built. */
    public void showOrderNo(String number) {
        orderNo.setText(number == null ? "" : number);
    }

    /** Keeps the same product selected after its line was replaced by + or -. */
    public void selectCartProduct(Product product) {
        cartTable.getItems().stream()
                .filter(line -> line.getProduct().equals(product))
                .findFirst()
                .ifPresent(line -> cartTable.getSelectionModel().select(line));
    }

    public void clearTypedProductId() {
        productID.clear();
    }

    public void showError(String message) {
        alert(Alert.AlertType.WARNING, message);
    }

    public void showInfo(String message) {
        alert(Alert.AlertType.INFORMATION, message);
    }

    private static void alert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /** Shows a product's picture in the menu table, through the image Adapter. */
    private static final class ProductImageCell extends TableCell<Product, Product> {
        private final ImageView view = new ImageView();

        @Override
        protected void updateItem(Product product, boolean empty) {
            super.updateItem(product, empty);
            if (empty || product == null) {
                setGraphic(null);
            } else {
                view.setImage(new StoredImageAdapter(product.getImageBytes()).toFxImage(IMAGE_WIDTH, IMAGE_HEIGHT));
                setGraphic(view);
            }
        }
    }
}