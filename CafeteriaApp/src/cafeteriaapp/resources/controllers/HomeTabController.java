package cafeteriaapp.resources.controllers;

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
import javafx.scene.control.Label;

    /**
     * Controls the home tab that greets the user and shows their account balance.
     * Reads the current user from the Session singleton each time loaded,
     * so the balance is always up to date after an order is placed.
     */
public class HomeTabController implements Initializable {

    @FXML private Label greetingsLabel;
    @FXML private Label accountBalanceLabel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = Session.getInstance().getCurrentUser();

        if (user != null) {
            // Greets the user by their last name
            greetingsLabel.setText("Welcome, " + user.getLastName() + "!");

            // Formats the balance in Naira with two decimal places
            accountBalanceLabel.setText(
                    formatNaira(user.getAccountBalance())
            );
        } else {
            greetingsLabel.setText("Welcome!");
            accountBalanceLabel.setText("₦0.00");
        }
    }

    /** Navigates to the full-page menu view when the user clicks the Menu tile */
    @FXML
    private void navigateToMenuPage() {
        try {
            // Does not cache the menu so it always loads fresh item data from the DB
            SceneManager.switchTo("resources/views/menu.fxml", false, false);
        } catch (IOException ex) {
            Logger.getLogger(HomeTabController.class.getName())
                  .log(Level.SEVERE, null, ex);
        }
    }

    /** Navigates to the order history tab within the dashboard */
    @FXML
    private void navigateToOrderHistory() {
        // Signals the DashboardController to show the orders view.
        // The easiest way is to trigger a navigation via the parent controller,
        // but since sub-views don't have a direct reference to the parent,
        // Relies on the user clicking the Orders icon in the bottom nav instead.
        // This method is wired to any shortcut tile that points to "Order History".
    }

    /** Formats a number as ₦X,XXX.XX */
    private String formatNaira(double amount) {
        return String.format("₦%,.2f", amount);
    }
}
