package cafeteriaapp.resources.controllers;

import cafeteriaapp.Cart;
import cafeteriaapp.SceneManager;
import cafeteriaapp.Session;
import cafeteriaapp.User;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

    /**
     * Controls the profile view inside the customer dashboard.
     * Displays the user's personal details and provides a logout button.
     */
public class ProfileController implements Initializable {

    @FXML private Label firstNameLabel;
    @FXML private Label lastNameLabel;
    @FXML private Label emailLabel;
    @FXML private Label roleLabel;
    @FXML private Label balanceLabel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = Session.getInstance().getCurrentUser();
        if (user != null) {
            firstNameLabel.setText(user.getFirstName());
            lastNameLabel.setText(user.getLastName());
            emailLabel.setText(user.getEmail());
            roleLabel.setText(capitalise(user.getRole()));
            balanceLabel.setText("₦" + String.format("%,.2f", user.getAccountBalance()));
        }
    }

    // -------------------------------------------------------------------------
    // Logout
    // -------------------------------------------------------------------------

    /**
     * Logs the user out by clearing the session and cart, then returning
     * to the login screen.
     */
    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to log out?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Logout");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                // Clears the session and cart so no data leaks to the next user
                Session.getInstance().logout();
                Cart.getInstance().clear();
                SceneManager.clearAllCache();

                try {
                    SceneManager.switchTo("resources/views/login.fxml", false);
                } catch (IOException ex) {
                    Logger.getLogger(ProfileController.class.getName())
                          .log(Level.SEVERE, null, ex);
                }
            }
        });
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private String capitalise(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
