package cafeteriaapp.resources.controllers;

import cafeteriaapp.DatabaseConnection;
import cafeteriaapp.Session;
import cafeteriaapp.User;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

    /**
     * Controls the wallet/account view inside the customer dashboard.
     * Shows the customer's current balance and lets them top up their account.
     */
public class WalletController implements Initializable {

    @FXML private Label    balanceLabel;
    @FXML private TextField topUpField;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refreshBalance();
    }

    // -------------------------------------------------------------------------
    // Balance display
    // -------------------------------------------------------------------------

    private void refreshBalance() {
        User user = Session.getInstance().getCurrentUser();
        if (user != null) {
            balanceLabel.setText("₦" + String.format("%,.2f", user.getAccountBalance()));
        } else {
            balanceLabel.setText("₦0.00");
        }
    }

    // -------------------------------------------------------------------------
    // Top-up
    // -------------------------------------------------------------------------

    /**
     * Adds funds to the customer's account.
     * Validates the amount, updates the DB, and refreshes the session balance.
     */
    @FXML
    private void handleTopUp() {
        User user = Session.getInstance().getCurrentUser();
        if (user == null) {
            showError("You must be logged in to top up.");
            return;
        }

        String amountText = topUpField.getText().trim();

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            showError("Please enter a valid amount.");
            return;
        }

        if (amount <= 0) {
            showError("Amount must be greater than zero.");
            return;
        }

        if (amount > 1_000_000) {
            showError("Maximum top-up per transaction is ₦1,000,000.");
            return;
        }

        // Updates the balance in the database
        Task<Double> topUpTask = new Task<>() {
            @Override
            protected Double call() throws Exception {
                try (Connection conn = DatabaseConnection.getConnect()) {
                    PreparedStatement stmt = conn.prepareStatement(
                            "UPDATE users SET account_balance = account_balance + ? " +
                            "WHERE id = ? RETURNING account_balance"
                    );
                    stmt.setDouble(1, amount);
                    stmt.setInt(2, user.getId());
                    var rs = stmt.executeQuery();
                    if (rs.next()) {
                        return rs.getDouble(1);
                    }
                    throw new SQLException("Balance update failed");
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        };

        topUpTask.setOnSucceeded(e -> {
            double newBalance = topUpTask.getValue();
            // Updates the session so other views see the new balance immediately
            user.setAccountBalance(newBalance);
            topUpField.clear();
            refreshBalance();
            showSuccess(String.format("₦%,.2f added to your wallet!\nNew balance: ₦%,.2f",
                    amount, newBalance));
        });

        topUpTask.setOnFailed(e ->
                showError("Top-up failed: " + topUpTask.getException().getMessage())
        );

        new Thread(topUpTask).start();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void showSuccess(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
