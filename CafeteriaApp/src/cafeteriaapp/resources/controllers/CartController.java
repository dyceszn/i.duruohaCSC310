package cafeteriaapp.resources.controllers;

import cafeteriaapp.Cart;
import cafeteriaapp.CartItem;
import cafeteriaapp.DatabaseConnection;
import cafeteriaapp.SceneManager;
import cafeteriaapp.Session;
import cafeteriaapp.User;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;

/**
    * Controls the cart and checkout screen.
    * Displays all items in the Cart singleton, lets the customer adjust quantities,
 * and handle the order placement process including balance deduction and DB writes.
 */
public class CartController implements Initializable {

    @FXML private VBox      cartItemsContainer;
    @FXML private Label     totalLabel;
    @FXML private Label     balanceLabel;
    @FXML private Button    placeOrderBtn;
    @FXML private StackPane overlayPane;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        renderCartItems();
        updateTotals();
    }

    /** Rebuilds the list of cart item rows from the Cart singleton */
    private void renderCartItems() {
        cartItemsContainer.getChildren().clear();

        List<CartItem> items = Cart.getInstance().getItems();

        if (items.isEmpty()) {
            Label empty = new Label("Your cart is empty. Go to the Menu to add items.");
            empty.getStyleClass().add("empty-label");
            cartItemsContainer.getChildren().add(empty);
            placeOrderBtn.setDisable(true);
            return;
        }

        placeOrderBtn.setDisable(false);

        for (CartItem ci : items) {
            cartItemsContainer.getChildren().add(buildCartRow(ci));
        }
    }

    /**
    * Builds one row for a cart item showing the name, quantity controls,
     * subtotal, and a remove button.
     */
    private HBox buildCartRow(CartItem ci) {
        HBox row = new HBox(12);
        row.getStyleClass().add("cart-row");
        row.setAlignment(Pos.CENTER_LEFT);

        // Item name
        Label nameLabel = new Label(ci.getMenuItem().getName());
        nameLabel.getStyleClass().add("cart-item-name");
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        // Decrease quantity button
        Button minusBtn = new Button("−");
        minusBtn.getStyleClass().add("qty-btn");

        // Quantity display
        Label qtyLabel = new Label(String.valueOf(ci.getQuantity()));
        qtyLabel.getStyleClass().add("qty-label");
        qtyLabel.setMinWidth(25);
        qtyLabel.setAlignment(Pos.CENTER);

        // Increase quantity button
        Button plusBtn = new Button("+");
        plusBtn.getStyleClass().add("qty-btn");

        // Subtotal for this line
        Label subtotalLabel = new Label("₦" + String.format("%,.2f", ci.getSubtotal()));
        subtotalLabel.getStyleClass().add("cart-subtotal");
        subtotalLabel.setMinWidth(90);
        subtotalLabel.setAlignment(Pos.CENTER_RIGHT);

        // Remove button
        Button removeBtn = new Button("✕");
        removeBtn.getStyleClass().add("remove-btn");

        // I wire up the quantity controls
        // Wires up the quantity controls
        minusBtn.setOnAction(e -> {
            int newQty = ci.getQuantity() - 1;
            Cart.getInstance().updateQuantity(ci.getMenuItem().getId(), newQty);
            renderCartItems();
            updateTotals();
        });

        plusBtn.setOnAction(e -> {
            // Prevents the user from ordering more than is in stock
            int maxStock = ci.getMenuItem().getQuantityInStock();
            int newQty   = ci.getQuantity() + 1;
            if (newQty > maxStock) {
                showError("Only " + maxStock + " units of " +
                          ci.getMenuItem().getName() + " are available.");
                return;
            }
            Cart.getInstance().updateQuantity(ci.getMenuItem().getId(), newQty);
            renderCartItems();
            updateTotals();
        });

        removeBtn.setOnAction(e -> {
            Cart.getInstance().removeItem(ci.getMenuItem().getId());
            renderCartItems();
            updateTotals();
        });

        row.getChildren().addAll(nameLabel, minusBtn, qtyLabel, plusBtn, subtotalLabel, removeBtn);
        return row;
    }

    /** I refresh the order total and the user's available balance displayed at the bottom */
    /** Refreshes the order total and the user's available balance displayed at the bottom */
    private void updateTotals() {
        double total = Cart.getInstance().getTotal();
        totalLabel.setText("Total: ₦" + String.format("%,.2f", total));

        User user = Session.getInstance().getCurrentUser();
        if (user != null) {
            balanceLabel.setText("Your balance: ₦" + String.format("%,.2f", user.getAccountBalance()));
        }
    }

    // -------------------------------------------------------------------------
    // Order placement
    // -------------------------------------------------------------------------

    /**
    * Validates the order, writes it to the database, deducts the balance,
     * update stock levels, clear the cart, and show a receipt.
     */
    @FXML
    private void handlePlaceOrder() {
        User user = Session.getInstance().getCurrentUser();
        if (user == null) {
            showError("You must be logged in to place an order.");
            return;
        }

        double total = Cart.getInstance().getTotal();

        // I check the customer has enough balance
        // Checks if the customer has enough balance
        if (user.getAccountBalance() < total) {
            showError(String.format(
                    "Insufficient balance.%n" +
                    "Order total:  ₦%,.2f%n" +
                    "Your balance: ₦%,.2f%n%n" +
                    "Please top up your wallet.",
                    total, user.getAccountBalance()
            ));
            return;
        }

        if (Cart.getInstance().isEmpty()) {
            showError("Your cart is empty.");
            return;
        }

        overlayPane.setVisible(true);

    List<CartItem> snapshot = Cart.getInstance().getItems(); // Takes a snapshot before clearing

        Task<Integer> orderTask = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                try (Connection conn = DatabaseConnection.getConnect()) {
                    conn.setAutoCommit(false); // Uses a transaction so all steps succeed or fail together

                    // 1. Insert the order header
                    PreparedStatement insertOrder = conn.prepareStatement(
                            "INSERT INTO orders (user_id, total_amount, status) VALUES (?, ?, 'pending')",
                            Statement.RETURN_GENERATED_KEYS
                    );
                    insertOrder.setInt(1, user.getId());
                    insertOrder.setDouble(2, total);
                    insertOrder.executeUpdate();

                    ResultSet keys = insertOrder.getGeneratedKeys();
                    if (!keys.next()) throw new SQLException("Failed to get order ID");
                    int orderId = keys.getInt(1);

                    // 2. Insert each order line item and reduce stock
                    PreparedStatement insertItem = conn.prepareStatement(
                            "INSERT INTO order_items (order_id, menu_item_id, quantity, unit_price, subtotal) " +
                            "VALUES (?, ?, ?, ?, ?)"
                    );
                    PreparedStatement reduceStock = conn.prepareStatement(
                            "UPDATE menu_items SET quantity_in_stock = quantity_in_stock - ? WHERE id = ?"
                    );

                    for (CartItem ci : snapshot) {
                        // Inserts the order line
                        insertItem.setInt(1, orderId);
                        insertItem.setInt(2, ci.getMenuItem().getId());
                        insertItem.setInt(3, ci.getQuantity());
                        insertItem.setDouble(4, ci.getMenuItem().getPrice());
                        insertItem.setDouble(5, ci.getSubtotal());
                        insertItem.addBatch();

                        // Reduces the stock count
                        reduceStock.setInt(1, ci.getQuantity());
                        reduceStock.setInt(2, ci.getMenuItem().getId());
                        reduceStock.addBatch();
                    }
                    insertItem.executeBatch();
                    reduceStock.executeBatch();

                    // 3. Deduct the total from the user's account balance
                    PreparedStatement deductBalance = conn.prepareStatement(
                            "UPDATE users SET account_balance = account_balance - ? WHERE id = ?"
                    );
                    deductBalance.setDouble(1, total);
                    deductBalance.setInt(2, user.getId());
                    deductBalance.executeUpdate();

                    conn.commit(); // Commits everything at once
                    return orderId;

                } catch (SQLException e) {
                    throw new RuntimeException("Order failed: " + e.getMessage(), e);
                }
            }
        };

        orderTask.setOnSucceeded(e -> {
            overlayPane.setVisible(false);
            int orderId = orderTask.getValue();

            // Updates the session user's balance immediately so the home tab shows the new value
            user.setAccountBalance(user.getAccountBalance() - total);

            // Builds and shows a receipt
            showReceipt(orderId, snapshot, total, user.getAccountBalance());

            // Clears the cart after the receipt is dismissed
            Cart.getInstance().clear();
        });

        orderTask.setOnFailed(e -> {
            overlayPane.setVisible(false);
            showError("Order failed: " + orderTask.getException().getMessage());
        });

        new Thread(orderTask).start();
    }

    /** I display a simple receipt dialog after a successful order */
    /** Displays a simple receipt dialog after a successful order */
    private void showReceipt(int orderId, List<CartItem> items, double total, double remainingBalance) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("═══════════════════════════════\n");
        receipt.append("       PAU CAFETERIA RECEIPT     \n");
        receipt.append("═══════════════════════════════\n");
        receipt.append("Order ID  : #").append(orderId).append("\n");
        receipt.append("Date/Time : ").append(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm"))
        ).append("\n");
        receipt.append("───────────────────────────────\n");

        for (CartItem ci : items) {
            receipt.append(String.format("%-22s x%d%n", ci.getMenuItem().getName(), ci.getQuantity()));
            receipt.append(String.format("  ₦%,.2f%n", ci.getSubtotal()));
        }

        receipt.append("───────────────────────────────\n");
        receipt.append(String.format("TOTAL        : ₦%,.2f%n", total));
        receipt.append(String.format("Bal. left    : ₦%,.2f%n", remainingBalance));
        receipt.append("═══════════════════════════════\n");
        receipt.append("   Thank you for your order!   ");

        Alert receiptAlert = new Alert(Alert.AlertType.INFORMATION);
        receiptAlert.setTitle("Order Placed!");
        receiptAlert.setHeaderText("Your order has been placed.");
        receiptAlert.setContentText(receipt.toString());
        receiptAlert.showAndWait();

        // Goes back to the dashboard after the customer closes the receipt
        try {
            SceneManager.switchTo("resources/views/dashboard.fxml", true);
        } catch (IOException ex) {
            Logger.getLogger(CartController.class.getName())
                  .log(Level.SEVERE, null, ex);
        }
    }

    // -------------------------------------------------------------------------
    // Navigation
    // -------------------------------------------------------------------------

    /** I go back to the menu so the customer can keep browsing */
    /** Goes back to the menu so the customer can keep browsing */
    @FXML
    private void handleBack() {
        try {
            SceneManager.switchTo("resources/views/menu.fxml", false, false);
        } catch (IOException ex) {
            Logger.getLogger(CartController.class.getName())
                  .log(Level.SEVERE, null, ex);
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}
