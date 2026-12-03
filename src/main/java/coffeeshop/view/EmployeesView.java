package coffeeshop.view;

import java.time.LocalDate;
import java.util.List;

import coffeeshop.controller.AppController;
import coffeeshop.domain.BloodGroup;
import coffeeshop.domain.Employee;
import coffeeshop.domain.EmployeeCategory;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * View for employees.fxml (admin only): the employee table, the form to add one,
 * and delete of the selected rows.
 */
public class EmployeesView {

    private final AppController app;

    @FXML
    private Label date;
    @FXML
    private Label time;
    @FXML
    private TextField empName;
    @FXML
    private TextField empEmail;
    @FXML
    private TextField empPhone;
    @FXML
    private TextField empAddress;
    @FXML
    private ChoiceBox<EmployeeCategory> empcatagory;
    @FXML
    private ChoiceBox<BloodGroup> bloodGroup;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TableView<Employee> EmpInfo;
    @FXML
    private TableColumn<Employee, String> colID;
    @FXML
    private TableColumn<Employee, String> colName;
    @FXML
    private TableColumn<Employee, String> colEmail;
    @FXML
    private TableColumn<Employee, String> colPhone;
    @FXML
    private TableColumn<Employee, String> colAddress;
    @FXML
    private TableColumn<Employee, EmployeeCategory> colCatagory;
    @FXML
    private TableColumn<Employee, BloodGroup> colBloodGroup;
    @FXML
    private TableColumn<Employee, LocalDate> colJoiningDate;
    @FXML
    private Label addedSuccess;

    public EmployeesView(AppController app) {
        this.app = app;
    }

    @FXML
    private void initialize() {
        Clock.start(date, time);
        empcatagory.getItems().setAll(EmployeeCategory.values());
        bloodGroup.getItems().setAll(BloodGroup.values());

        EmpInfo.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        colID.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colCatagory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colBloodGroup.setCellValueFactory(new PropertyValueFactory<>("bloodGroup"));
        colJoiningDate.setCellValueFactory(new PropertyValueFactory<>("joiningDate"));

        app.loadEmployees(this);
    }

    @FXML
    private void addButtonAction() {
        app.addEmployee(this);
    }

    @FXML
    private void deleteButtonAction() {
        app.deleteEmployees(this);
    }

    @FXML
    private void clearButtonAction() {
        clearForm();
        addedSuccess.setText("");
    }

    // ---- what AppController reads ----

    public String getName() {
        return empName.getText();
    }

    public String getEmail() {
        return empEmail.getText();
    }

    public String getPhone() {
        return empPhone.getText();
    }

    public String getAddress() {
        return empAddress.getText();
    }

    public EmployeeCategory getCategory() {
        return empcatagory.getValue();
    }

    public BloodGroup getBloodGroup() {
        return bloodGroup.getValue();
    }

    public LocalDate getJoiningDate() {
        return datePicker.getValue();
    }

    public List<Employee> getSelectedEmployees() {
        return List.copyOf(EmpInfo.getSelectionModel().getSelectedItems());
    }

    // ---- what AppController shows ----

    public void showEmployees(List<Employee> employees) {
        EmpInfo.getItems().setAll(employees);
    }

    public void addToTable(Employee employee) {
        EmpInfo.getItems().add(employee);
    }

    public void removeFromTable(List<Employee> employees) {
        EmpInfo.getItems().removeAll(employees);
    }

    public void clearForm() {
        empName.clear();
        empEmail.clear();
        empPhone.clear();
        empAddress.clear();
        empcatagory.setValue(null);
        bloodGroup.setValue(null);
        datePicker.setValue(null);
    }

    public void showMessage(String message) {
        addedSuccess.setText(message);
    }
}