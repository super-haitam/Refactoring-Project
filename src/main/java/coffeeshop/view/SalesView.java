package coffeeshop.view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import coffeeshop.controller.AppController;
import coffeeshop.domain.Sale;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * View for sales.fxml (admin only): every paid order.
 */
public class SalesView {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM,yyyy");

    private final AppController app;

    @FXML
    private Label date;
    @FXML
    private Label time;
    @FXML
    private TableView<Sale> salesTable;
    @FXML
    private TableColumn<Sale, LocalDate> colDate;
    @FXML
    private TableColumn<Sale, String> colOrderNo;
    @FXML
    private TableColumn<Sale, Integer> colAmount;

    public SalesView(AppController app) {
        this.app = app;
    }

    @FXML
    private void initialize() {
        Clock.start(date, time);
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDate.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate day, boolean empty) {
                super.updateItem(day, empty);
                setText(empty || day == null ? null : day.format(DATE));
            }
        });
        colOrderNo.setCellValueFactory(new PropertyValueFactory<>("orderNo"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));

        app.loadSales(this);
    }

    public void showSales(List<Sale> sales) {
        salesTable.getItems().setAll(sales);
    }

    public void showError(String message) {
        salesTable.setPlaceholder(new Label(message));
    }
}