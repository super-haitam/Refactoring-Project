package coffeeshop.controller;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Optional;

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
import coffeeshop.view.ForgetPasswordView;
import coffeeshop.view.LoginView;
import coffeeshop.view.SignInView;
import coffeeshop.view.SignUpView;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * The single controller of the MVC design.
 *
 * Views forward every user action here. For each action it reads the inputs from the view,
 * calls one service method, and tells the view what to show. It is also the only class that
 * loads FXML and switches screens, and it keeps the signed-in UserSession.
 */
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

    /** Opens the login window with the sign-in form. */
    public void start() {
        Scene scene = new Scene(load(Screen.LOGIN));
        scene.getStylesheets().add(stylesheet("login.css"));
        loginStage.setTitle("Shop Management");
        loginStage.setScene(scene);
        loginStage.show();
    }

    /** Called by LoginView when it is created, so forms can be put into it. */
    public void setLoginView(LoginView view) {
        this.loginView = view;
    }

    /** SIGN IN / SIGN UP buttons of the login window: slides the form panel and shows that form. */
    public void showLoginForm(Screen form) {
        loginView.showForm(load(form), form == Screen.SIGN_UP);
    }

    /** "Forget password?" link: opens the reset form in its own window, as the original did. */
    public void openForgetPassword() {
        Stage stage = new Stage();
        stage.setTitle("Reset Password");
        stage.setScene(new Scene(load(Screen.FORGET_PASSWORD)));
        stage.show();
    }

    /** After a successful sign in. */
    private void openMainShell() {
        // TODO (next step): load Screen.MAIN_SHELL in a new stage and close the login stage.
        new Alert(Alert.AlertType.INFORMATION,
                "Signed in as " + session.getUsername() + " (" + session.getRole() + ")").showAndWait();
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

    // ------------------------------------------------------------------ FXML loading

    /**
     * Loads a screen's FXML. The controller factory creates the view named in fx:controller
     * and hands it this AppController, so every view talks to the same controller.
     */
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
}