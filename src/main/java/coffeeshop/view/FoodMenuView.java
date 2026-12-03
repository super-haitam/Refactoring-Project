package coffeeshop.view;

import java.io.File;
import java.util.List;

import coffeeshop.controller.AppController;
import coffeeshop.domain.Product;
import coffeeshop.domain.ProductType;
import coffeeshop.image.FileImageAdapter;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

/**
 * View for food-menu.fxml: the product table, the form to add a product with its
 * picture, and delete by typed ID or selected rows.
 */
public class FoodMenuView {

    private final AppController app;
    private final FileChooser imageChooser = new FileChooser();

    /** The picture the user chose, wrapped by the Adapter; null until one is chosen. */
    private FileImageAdapter chosenImage;

    @FXML
    private Label date;
    @FXML
    private Label time;
    @FXML
    private TextField productID;
    @FXML
    private TextField productName;
    @FXML
    private TextField productPrice;
    @FXML
    private ChoiceBox<ProductType> productType;
    @FXML
    private ImageView selectImage;
    @FXML
    private TableView<Product> FoodAddTable;
    @FXML
    private TableColumn<Product, String> colID;
    @FXML
    private TableColumn<Product, String> colName;
    @FXML
    private TableColumn<Product, ProductType> colType;
    @FXML
    private TableColumn<Product, Integer> colPrice;
    @FXML
    private TableColumn<Product, Product> colImage;
    @FXML
    private Label addedSuccess;
    @FXML
    private TextField deleteProduct;

    public FoodMenuView(AppController app) {
        this.app = app;
    }

    @FXML
    private void initialize() {
        Clock.start(date, time);
        productType.getItems().setAll(ProductType.values());
        imageChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images (*.jpg, *.png)", "*.jpg", "*.JPG", "*.jpeg", "*.png", "*.PNG"));

        FoodAddTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        colID.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        ProductImageCell.install(colImage);

        app.loadFoodMenu(this);
    }

    @FXML
    private void ChooseProductIMG() {
        File file = imageChooser.showOpenDialog(selectImage.getScene().getWindow());
        if (file != null) {
            chosenImage = new FileImageAdapter(file);
            selectImage.setImage(chosenImage.toFxImage(selectImage.getFitWidth(), selectImage.getFitHeight()));
        }
    }

    @FXML
    private void AddProductButtonAction() {
        app.addProduct(this);
    }

    @FXML
    private void DeleteProductAction() {
        app.deleteProducts(this);
    }

    @FXML
    private void clearButtonAction() {
        clearForm();
        addedSuccess.setText("");
    }

    // ---- what AppController reads ----

    public String getProductId() {
        return productID.getText();
    }

    public String getProductName() {
        return productName.getText();
    }

    public String getPriceText() {
        return productPrice.getText();
    }

    public ProductType getProductType() {
        return productType.getValue();
    }

    /** The chosen picture's bytes, or null if none was chosen. */
    public byte[] getImageBytes() {
        return chosenImage == null ? null : chosenImage.readBytes();
    }

    /** The ID typed in the delete field ("" if none). */
    public String getIdToDelete() {
        return deleteProduct.getText();
    }

    public List<Product> getSelectedProducts() {
        return List.copyOf(FoodAddTable.getSelectionModel().getSelectedItems());
    }

    // ---- what AppController shows ----

    public void showProducts(List<Product> products) {
        FoodAddTable.getItems().setAll(products);
    }

    public void addToTable(Product product) {
        FoodAddTable.getItems().add(product);
    }

    /** Removes the rows whose product has one of these IDs. */
    public void removeFromTable(List<String> ids) {
        FoodAddTable.getItems().removeIf(p -> ids.contains(p.getId()));
        deleteProduct.clear();
    }

    public void clearForm() {
        productID.clear();
        productName.clear();
        productPrice.clear();
        productType.setValue(null);
        selectImage.setImage(null);
        chosenImage = null;
    }

    public void showMessage(String message) {
        addedSuccess.setText(message);
    }
}