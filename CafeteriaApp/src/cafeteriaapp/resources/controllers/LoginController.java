package cafeteriaapp.resources.controllers;

import cafeteriaapp.DatabaseConnection;
import cafeteriaapp.SceneManager;
import cafeteriaapp.Session;
import cafeteriaapp.User;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import org.mindrot.jbcrypt.BCrypt;

    /**
     * Controls the login and signup screen.
     * On successful login routes the user to either the customer dashboard
     * or the manager dashboard depending on their role in the database.
     */
public class LoginController implements Initializable {

    // --- Login tab fields ---
    @FXML private TextField         emailTextField;
    @FXML private PasswordField     passwordField;
    @FXML private TextField         visiblePasswordField;
    @FXML private FontAwesomeIconView eyeIcon;
    @FXML private Button            continueBtn;

    // --- Sign-up tab fields ---
    @FXML private TextField         firstNameField;
    @FXML private TextField         lastNameField;
    @FXML private TextField         signUpEmailField;
    @FXML private PasswordField     signUpPasswordField;
    @FXML private TextField         signUpVisiblePasswordField;
    @FXML private PasswordField     signUpConfirmPasswordField;
    @FXML private TextField         signUpVisibleConfirmPasswordField;
    @FXML private FontAwesomeIconView signUpEyeIcon;
    @FXML private FontAwesomeIconView signUpConfirmEyeIcon;
    @FXML private Label             passwordErrorLabel;
    @FXML private Button            submitBtn;

    // --- Shared ---
    @FXML private TabPane   tabPane;
    @FXML private Tab       loginTab;
    @FXML private Tab       signUpTab;
    @FXML private Label     signUpLabel;
    @FXML private StackPane overlayPane;

    // Tracks whether each password is currently visible as plain text
    private boolean showPassword;
    private boolean showSignUpPassword;
    private boolean showSignUpConfirmPassword;

    // -------------------------------------------------------------------------
    // Initialization
    // -------------------------------------------------------------------------

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        overlayPane.setVisible(false);
        passwordErrorLabel.setVisible(false);

        // Keeps the visible and hidden password fields in sync
        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());
        signUpPasswordField.textProperty().bindBidirectional(signUpVisiblePasswordField.textProperty());
        signUpConfirmPasswordField.textProperty().bindBidirectional(signUpVisibleConfirmPasswordField.textProperty());

        // Disables the login button until both email and password are filled in
        continueBtn.disableProperty().bind(
                emailTextField.textProperty().isEmpty()
                        .or(passwordField.textProperty().isEmpty())
        );

        // Disables the submit button until all required sign-up fields have text
        submitBtn.disableProperty().bind(
                signUpEmailField.textProperty().isEmpty()
                        .or(signUpPasswordField.textProperty().isEmpty())
                        .or(signUpConfirmPasswordField.textProperty().isEmpty())
        );

        // Shows a live error when the confirm-password field doesn't match
        signUpConfirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!signUpPasswordField.getText().equals(newVal)) {
                passwordErrorLabel.setText("Passwords do not match");
                passwordErrorLabel.setVisible(true);
            } else {
                passwordErrorLabel.setText("");
                passwordErrorLabel.setVisible(false);
            }
        });
    }

    // -------------------------------------------------------------------------
    // Login
    // -------------------------------------------------------------------------

    @FXML
    private void handleLogin(ActionEvent event) {
        String email    = emailTextField.getText().trim();
        String password = passwordField.getText();

        if (!isValidEmail(email)) {
            showFieldError(emailTextField, "Please enter a valid email");
            return;
        }

        overlayPane.setVisible(true);

        // Runs the database query on a background thread to keep the UI responsive
        Task<User> loginTask = new Task<>() {
            @Override
            protected User call() throws Exception {
                try (Connection conn = DatabaseConnection.getConnect()) {

                    PreparedStatement stmt = conn.prepareStatement(
                            "SELECT id, first_name, last_name, email, password, " +
                            "role, account_balance FROM users WHERE email = ?"
                    );
                    stmt.setString(1, email);
                    ResultSet rs = stmt.executeQuery();

                    if (rs.next()) {
                        // Found a user with this email
                        String storedHash = rs.getString("password");
                        String role       = rs.getString("role");
                        int    id         = rs.getInt("id");
                        String firstName  = rs.getString("first_name");
                        String lastName   = rs.getString("last_name");
                        double balance    = rs.getDouble("account_balance");

                        // Managers can log in with any password per the spec;
                        // regular customers must pass BCrypt verification
                        boolean passwordOk = "manager".equalsIgnoreCase(role)
                            ? true
                                : BCrypt.checkpw(password, storedHash);

                        if (passwordOk) {
                            return new User(id, firstName, lastName, email, role, balance);
                        }

                    } else if ("manager@paucafe.com".equalsIgnoreCase(email)) {
                        // Allows the hardcoded manager to log in even when not yet
                        // seeded into the database (any password accepted)
                        return new User(0, "Admin", "Manager", email, "manager", 0.0);
                    }

                } catch (SQLException e) {
                    throw new RuntimeException("Database error: " + e.getMessage(), e);
                }

                return null; // null signals wrong credentials
            }
        };

        loginTask.setOnSucceeded(e -> {
            overlayPane.setVisible(false);
            User user = loginTask.getValue();

            if (user != null) {
                // Stores the logged-in user so every controller can access it
                Session.getInstance().setCurrentUser(user);
                // Clears stale cached screens so they reload fresh next visit
                SceneManager.clearAllCache();

                try {
                    if (user.isManager()) {
                        // Managers go to the manager dashboard
                        SceneManager.switchTo("resources/views/manager-dashboard.fxml", true);
                    } else {
                        // Customers go to the customer dashboard
                        SceneManager.switchTo("resources/views/dashboard.fxml", true);
                    }
                } catch (IOException ex) {
                    Logger.getLogger(LoginController.class.getName())
                          .log(Level.SEVERE, null, ex);
                    showError("Failed to open dashboard.");
                }
            } else {
                showError("Invalid email or password. Please try again.");
            }
        });

        loginTask.setOnFailed(e -> {
            overlayPane.setVisible(false);
            showError("Login failed: " + loginTask.getException().getMessage());
        });

        new Thread(loginTask).start();
    }

    // -------------------------------------------------------------------------
    // Sign-up
    // -------------------------------------------------------------------------

    @FXML
    private void handleSignUp() {
        String firstName = firstNameField.getText().trim();
        String lastName  = lastNameField.getText().trim();
        String email     = signUpEmailField.getText().trim();
        String password  = signUpPasswordField.getText();

        // Validates the basic inputs before touching the database
        if (firstName.isEmpty() || lastName.isEmpty()) {
            showError("Please enter your first and last name.");
            return;
        }
        if (!isValidEmail(email)) {
            showFieldError(signUpEmailField, "Please enter a valid email");
            return;
        }
        if (!signUpPasswordField.getText().equals(signUpConfirmPasswordField.getText())) {
            showError("Passwords do not match.");
            return;
        }

        // Hashes the password with BCrypt before storing it
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        overlayPane.setVisible(true);

        Task<Boolean> signUpTask = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                try (Connection conn = DatabaseConnection.getConnect()) {

                    // Checks whether this email is already registered
                    PreparedStatement check = conn.prepareStatement(
                            "SELECT id FROM users WHERE email = ?"
                    );
                    check.setString(1, email);
                    if (check.executeQuery().next()) {
                        return false; // email taken
                    }

                    // Inserts the new customer account with a zero starting balance
                    PreparedStatement insert = conn.prepareStatement(
                            "INSERT INTO users (first_name, last_name, email, password, role, account_balance) " +
                            "VALUES (?, ?, ?, ?, 'customer', 0.00)"
                    );
                    insert.setString(1, firstName);
                    insert.setString(2, lastName);
                    insert.setString(3, email);
                    insert.setString(4, hashedPassword);
                    return insert.executeUpdate() > 0;

                } catch (SQLException ex) {
                    throw new RuntimeException("Database error: " + ex.getMessage(), ex);
                }
            }
        };

        signUpTask.setOnSucceeded(e -> {
            overlayPane.setVisible(false);
            if (signUpTask.getValue()) {
                showSuccess("Account created! You can now log in.");
                tabPane.getSelectionModel().select(loginTab);
            } else {
                showError("An account with this email already exists.");
            }
        });

        signUpTask.setOnFailed(e -> {
            overlayPane.setVisible(false);
            showError("Sign-up failed: " + signUpTask.getException().getMessage());
        });

        new Thread(signUpTask).start();
    }

    // -------------------------------------------------------------------------
    // Password visibility toggles
    // -------------------------------------------------------------------------

    @FXML
    private void handleShowPassword() {
        showPassword = !showPassword;
        passwordField.setVisible(!showPassword);
        passwordField.setManaged(!showPassword);
        visiblePasswordField.setVisible(showPassword);
        visiblePasswordField.setManaged(showPassword);
        eyeIcon.setGlyphName(showPassword
                ? FontAwesomeIcon.EYE_SLASH.name()
                : FontAwesomeIcon.EYE.name());
    }

    @FXML
    private void handleSignUpShowPassword() {
        showSignUpPassword = !showSignUpPassword;
        signUpPasswordField.setVisible(!showSignUpPassword);
        signUpPasswordField.setManaged(!showSignUpPassword);
        signUpVisiblePasswordField.setVisible(showSignUpPassword);
        signUpVisiblePasswordField.setManaged(showSignUpPassword);
        signUpEyeIcon.setGlyphName(showSignUpPassword
                ? FontAwesomeIcon.EYE_SLASH.name()
                : FontAwesomeIcon.EYE.name());
    }

    @FXML
    private void handleSignUpShowConfirmPassword() {
        showSignUpConfirmPassword = !showSignUpConfirmPassword;
        signUpConfirmPasswordField.setVisible(!showSignUpConfirmPassword);
        signUpConfirmPasswordField.setManaged(!showSignUpConfirmPassword);
        signUpVisibleConfirmPasswordField.setVisible(showSignUpConfirmPassword);
        signUpVisibleConfirmPasswordField.setManaged(showSignUpConfirmPassword);
        signUpConfirmEyeIcon.setGlyphName(showSignUpConfirmPassword
                ? FontAwesomeIcon.EYE_SLASH.name()
                : FontAwesomeIcon.EYE.name());
    }

    // -------------------------------------------------------------------------
    // Tab navigation
    // -------------------------------------------------------------------------

    @FXML
    private void switchToSignUpTab() {
        tabPane.getSelectionModel().select(signUpTab);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /** Adds a red border and tooltip to a text field to signal a validation error */
    private void showFieldError(TextField field, String message) {
        field.getStyleClass().add("field-error");
        field.setTooltip(new Tooltip(message));
        field.textProperty().addListener((obs, o, n) -> {
            field.getStyleClass().remove("field-error");
            field.setTooltip(null);
        });
    }

    /** Validates a basic email format using a simple regex */
    private boolean isValidEmail(String email) {
        return email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message, ButtonType.OK).showAndWait();
    }

    private void showSuccess(String message) {
        new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK).showAndWait();
    }
}
