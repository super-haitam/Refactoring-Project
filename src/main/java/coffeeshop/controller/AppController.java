package coffeeshop.controller;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Optional;
import java.util.List;
import coffeeshop.domain.Product;
import coffeeshop.domain.Sale;
import coffeeshop.view.SalesView;
import coffeeshop.view.OrderView;
import coffeeshop.view.SettingsView;
import coffeeshop.data.AccountRepository;
import coffeeshop.data.ConnectionProvider;
import coffeeshop.data.DataAccessException;
import coffeeshop.data.EmployeeRepository;
import coffeeshop.data.ProductRepository;
import coffeeshop.data.SaleRepository;
import coffeeshop.domain.UserSession;
import coffeeshop.service.AuthService;
import coffeeshop.service.EmployeeService;
import coffeeshop.service.OrderService;
import coffeeshop.service.ProductService;
import coffeeshop.service.SalesService;
import coffeeshop.service.ValidationException;
import coffeeshop.view.DashboardView;
import coffeeshop.view.ForgetPasswordView;
import coffeeshop.view.LoginView;
import coffeeshop.view.MainShellView;
import coffeeshop.view.SignInView;
import coffeeshop.view.SignUpView;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import java.util.ArrayList;
import coffeeshop.domain.Employee;
import coffeeshop.view.EmployeesView;import coffeeshop.view.FoodMenuView;

public class AppController {

    private static final String DATABASE_DOWN = "Cannot reach the database";

    private final Stage loginStage;

    private final AuthService auth;
    private final ProductService products;
    private final EmployeeService employees;
    private final SalesService sales;
    private final OrderService orders;

    private UserSession session;
    private LoginView loginView;
    private Stage shellStage;
    private MainShellView shellView;

    public AppController(Stage stage) {
        this.loginStage = stage;
        // Wiring: one ConnectionProvider (Singleton) -> repositories (Template Method) -> services (Facade)
        ConnectionProvider db = ConnectionProvider.getInstance();
        ProductRepository productRepository = new ProductRepository(db);
        EmployeeRepository employeeRepository = new EmployeeRepository(db);
        SaleRepository saleRepository = new SaleRepository(db);
        this.auth = new AuthService(new AccountRepository(db));
        this.products = new ProductService(productRepository);
        this.employees = new EmployeeService(employeeRepository);
        this.sales = new SalesService(saleRepository, employeeRepository);
        this.orders = new OrderService(productRepository, saleRepository);
    }

    // ------------------------------------------------------------------ navigation

    public void start() {
        Scene scene = new Scene(load(Screen.LOGIN));
        scene.getStylesheets().add(stylesheet("login.css"));
        loginStage.setTitle("Shop Management");
        loginStage.setScene(scene);
        loginStage.show();
    }

    public void setLoginView(LoginView view) {
        this.loginView = view;
    }

    public void showLoginForm(Screen form) {
        loginView.showForm(load(form), form == Screen.SIGN_UP);
    }

    public void openForgetPassword() {
        Stage stage = new Stage();
        stage.setTitle("Reset Password");
        stage.setScene(new Scene(load(Screen.FORGET_PASSWORD)));
        stage.show();
    }

    private void openMainShell() {
        shellStage = new Stage();
        shellStage.setTitle("Dashboard");
        shellStage.setScene(new Scene(load(Screen.MAIN_SHELL)));
        shellView.showUser(session.getUsername(), session.getRole().label());
        // first pane, as in the original: dashboard for an admin, order screen for an employee
        showPane(session.isAdmin() ? Screen.DASHBOARD : Screen.ORDER);
        loginStage.hide();
        shellStage.show();
    }

    public void setShellView(MainShellView view) {
        this.shellView = view;
    }

    public void showPane(Screen pane) {
        Screen allowed = pane.isAdminOnly() && !session.isAdmin() ? Screen.ACCESS_DENIED : pane;
        shellView.setContent(load(allowed));
    }

    public void signOut() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Sign Out");
        alert.setHeaderText("You are about to sign out");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            session = null;
            shellView = null;
            shellStage.close();
            start();
        }
    }

    // ------------------------------------------------------------------ login window actions

    public void signIn(SignInView view) {
        try {
            Optional<UserSession> result = auth.login(view.getSelectedRole(), view.getUsername(), view.getPassword());
            view.clearPassword();
            if (result.isEmpty()) {
                view.showError("Invalid information");
                return;
            }
            session = result.get();
            view.clearFields();
            openMainShell();
        } catch (ValidationException e) {
            view.showError(e.getMessage());
        } catch (DataAccessException e) {
            view.showError(DATABASE_DOWN);
        }
    }

    public void signUp(SignUpView view) {
        try {
            if (!view.isEmployeeSelected()) {
                throw new ValidationException("Choose Employee first");
            }

            auth.signUp(view.getName(), view.getEmail(), view.getPhone(),
                    view.getUsername(), view.getPassword(), view.getPin());
            employees.registerSignedUpEmployee(view.getName(), view.getEmail(), view.getPhone());   // AT12
            view.clearFields();
            view.showMessage("Signed up successfully");

            view.clearFields();
            view.showMessage("Signed up successfully");
        } catch (ValidationException e) {
            view.showMessage(e.getMessage());
        } catch (DataAccessException e) {
            view.showMessage(DATABASE_DOWN);
        }
    }

    public void resetPassword(ForgetPasswordView view) {
        try {
            auth.resetPassword(view.getSelectedRole(), view.getUsername(), view.getPin(),
                    view.getNewPassword(), view.getConfirmPassword());
            view.showStatus("Password Changed Successfully");
        } catch (ValidationException e) {
            view.showStatus(e.getMessage());
        } catch (DataAccessException e) {
            view.showStatus(DATABASE_DOWN);
        }
    }

    // ------------------------------------------------------------------ panes

    public void loadDashboard(DashboardView view) {
        try {
            view.showStatistics(sales.orderCount(), sales.totalRevenue(), sales.employeeCount());
        } catch (DataAccessException e) {
            view.showError(DATABASE_DOWN);
        }
    }

    // ------------------------------------------------------------------ FXML loading

    Parent load(Screen screen) {
        URL url = getClass().getResource(screen.fxmlPath());
        if (url == null) {
            throw new IllegalStateException("FXML file not found: " + screen.fxmlPath());
        }
        FXMLLoader loader = new FXMLLoader(url);
        loader.setControllerFactory(this::createView);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load " + screen.fxmlPath(), e);
        }
    }

    private Object createView(Class<?> viewClass) {
        try {
            return viewClass.getConstructor(AppController.class).newInstance(this);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("View needs a public constructor (AppController): " + viewClass.getName(), e);
        }
    }

    private String stylesheet(String name) {
        return getClass().getResource("/coffeeshop/css/" + name).toExternalForm();
    }
    // ------------------------------------------------------------------ order screen

    public void loadOrderScreen(OrderView view) {
        view.showCart(orders.currentOrder().getCart());
        view.showOrderNo(orders.currentOrder().getOrderNo());
        try {
            view.showMenu(orders.listProducts());
        } catch (DataAccessException e) {
            view.showError(DATABASE_DOWN);
        }
    }

    public void addToOrder(OrderView view) {
        orderAction(view, () -> {
            String id = view.getTypedProductId();
            if (id != null && !id.isBlank()) {
                orders.addProductById(id);
                view.clearTypedProductId();
                return;
            }
            List<Product> selected = view.getSelectedMenuProducts();
            if (selected.isEmpty()) {
                throw new ValidationException("Select a product first");
            }
            selected.forEach(orders::addProduct);
        });
    }

    public void changeQuantity(OrderView view, int delta) {
        Product product = view.getSelectedCartProduct();
        orderAction(view, () -> orders.changeQuantity(product, delta));
        view.selectCartProduct(product);
    }

    public void removeFromOrder(OrderView view) {
        orderAction(view, () -> orders.removeLine(view.getSelectedCartProduct()));
    }

    public void clearOrder(OrderView view) {
        orderAction(view, () -> {
            view.clearTypedProductId();
            if (orders.currentOrder().canEdit()) {
                orders.clear();
            } else {
                orders.cancel();
            }
        });
    }

    public void proceed(OrderView view) {
        orderAction(view, orders::proceed);
    }

    public void pay(OrderView view) {
        orderAction(view, () -> {
            Sale sale = orders.pay();
            view.showInfo("Order " + sale.getOrderNo() + " paid: BDT " + sale.getAmount());
        });
    }

    private void orderAction(OrderView view, Runnable action) {
        try {
            action.run();
        } catch (IllegalStateException | ValidationException e) {
            view.showError(e.getMessage());
        } catch (DataAccessException e) {
            view.showError(DATABASE_DOWN);
        }
        view.showOrderNo(orders.currentOrder().getOrderNo());
    }
    // ------------------------------------------------------------------ food menu screen

    public void loadFoodMenu(FoodMenuView view) {
        try {
            view.showProducts(products.listProducts());
        } catch (DataAccessException e) {
            view.showMessage(DATABASE_DOWN);
        }
    }

    public void addProduct(FoodMenuView view) {
        try {
            Product product = products.addProduct(view.getProductId(), view.getProductName(),
                    view.getPriceText(), view.getProductType(), view.getImageBytes());
            view.addToTable(product);
            view.clearForm();
            view.showMessage("Added successfully");
        } catch (ValidationException e) {
            view.showMessage(e.getMessage());
        } catch (UncheckedIOException e) {
            view.showMessage("Cannot read the chosen image");
        } catch (DataAccessException e) {
            view.showMessage(DATABASE_DOWN);
        }
    }

    public void deleteProducts(FoodMenuView view) {
        List<String> ids = new ArrayList<>();
        String typed = view.getIdToDelete();
        if (typed != null && !typed.isBlank()) {
            ids.add(typed.trim());
        } else {
            view.getSelectedProducts().forEach(p -> ids.add(p.getId()));
        }
        try {
            if (ids.isEmpty()) {
                throw new ValidationException("Select a product to delete");
            }
            for (String id : ids) {
                products.deleteProduct(id);
            }
            view.removeFromTable(ids);
            view.showMessage("Deleted successfully");
        } catch (ValidationException e) {
            view.showMessage(e.getMessage());
        } catch (DataAccessException e) {
            view.showMessage(DATABASE_DOWN);
        }
    }
    // ------------------------------------------------------------------ employees screen

    public void loadEmployees(EmployeesView view) {
        try {
            view.showEmployees(employees.listEmployees());
        } catch (DataAccessException e) {
            view.showMessage(DATABASE_DOWN);
        }
    }

    public void addEmployee(EmployeesView view) {
        try {
            Employee employee = employees.addEmployee(view.getName(), view.getEmail(), view.getPhone(),
                    view.getAddress(), view.getCategory(), view.getBloodGroup(), view.getJoiningDate());
            view.addToTable(employee);
            view.clearForm();
            view.showMessage("Added successfully");
        } catch (ValidationException e) {
            view.showMessage(e.getMessage());
        } catch (DataAccessException e) {
            view.showMessage(DATABASE_DOWN);
        }
    }

    public void deleteEmployees(EmployeesView view) {
        List<Employee> selected = view.getSelectedEmployees();
        try {
            if (selected.isEmpty()) {
                throw new ValidationException("Select an employee to delete");
            }
            for (Employee employee : selected) {
                employees.deleteEmployee(employee.getId());
            }
            view.removeFromTable(selected);
            view.showMessage("Deleted successfully");
        } catch (ValidationException e) {
            view.showMessage(e.getMessage());
        } catch (DataAccessException e) {
            view.showMessage(DATABASE_DOWN);
        }
    }
    // ------------------------------------------------------------------ sales screen

    public void loadSales(SalesView view) {
        try {
            view.showSales(sales.listSales());
        } catch (DataAccessException e) {
            view.showError(DATABASE_DOWN);
        }
    }
    // ------------------------------------------------------------------ settings screen

    public void loadSettings(SettingsView view) {
        try {
            view.showProfile(auth.loadProfile(session));
        } catch (ValidationException e) {
            view.showMessage(e.getMessage());
        } catch (DataAccessException e) {
            view.showMessage(DATABASE_DOWN);
        }
    }

    public void updateProfile(SettingsView view) {
        try {
            auth.updateProfile(session, view.getName(), view.getEmail(), view.getPhone());
            view.showMessage("Updated Successfully");
        } catch (ValidationException e) {
            view.showMessage(e.getMessage());
        } catch (DataAccessException e) {
            view.showMessage(DATABASE_DOWN);
        }
    }

    public void changePassword(SettingsView view) {
        try {
            auth.changePassword(session, view.getOldPassword(), view.getNewPassword(), view.getConfirmPassword());
            view.clearPasswords();
            view.showMessage("Password Changed Successfully");
        } catch (ValidationException e) {
            view.showMessage(e.getMessage());
        } catch (DataAccessException e) {
            view.showMessage(DATABASE_DOWN);
        }
    }


}

