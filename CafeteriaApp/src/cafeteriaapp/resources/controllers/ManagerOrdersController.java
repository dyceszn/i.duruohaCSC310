package cafeteriaapp.resources.controllers;

import cafeteriaapp.DatabaseConnection;
import cafeteriaapp.Order;
import cafeteriaapp.OrderItem;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

    /**
     * Controls the Orders Management sub-view in the manager dashboard.
     * Shows all customer orders and lets the manager mark them as completed.
     */
public class ManagerOrdersController implements Initializable {

    @FXML private TableView<Order>             ordersTable;
    @FXML private TableColumn<Order, Integer>  colOrderId;
    @FXML private TableColumn<Order, String>   colCustomer;
    @FXML private TableColumn<Order, String>   colDate;
    @FXML private TableColumn<Order, String>   colTotal;
    @FXML private TableColumn<Order, String>   colStatus;
    @FXML private TextArea                     detailsArea;
    @FXML private Label                        noOrdersLabel;

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        loadOrders();

        // Shows the detail breakdown when the manager clicks a row
        ordersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, selected) -> {
                    if (selected != null) showDetails(selected);
                }
        );
    }

    // -------------------------------------------------------------------------
    // Table setup
    // -------------------------------------------------------------------------

    private void setupColumns() {
        colOrderId.setCellValueFactory(d ->
                new SimpleIntegerProperty(d.getValue().getId()).asObject());
        // Displays the customer's full name which is fetched via a JOIN in loadOrders()
        colCustomer.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getCustomerName()));
        colDate.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getOrderDate() != null
                        ? d.getValue().getOrderDate().format(DATE_FMT) : "—"));
        colTotal.setCellValueFactory(d ->
                new SimpleStringProperty("₦" + String.format("%,.2f", d.getValue().getTotalAmount())));
        colStatus.setCellValueFactory(d ->
                new SimpleStringProperty(capitalise(d.getValue().getStatus())));
    }

    // -------------------------------------------------------------------------
    // Data loading
    // -------------------------------------------------------------------------

    /** Fetches all orders from every customer, joining with the users table for names */
    private void loadOrders() {
        Task<List<Order>> task = new Task<>() {
            @Override
            protected List<Order> call() throws Exception {
                List<Order> orders = new ArrayList<>();
                try (Connection conn = DatabaseConnection.getConnect()) {

                    PreparedStatement stmt = conn.prepareStatement(
                            "SELECT o.id, o.user_id, o.order_date, o.total_amount, o.status, " +
                            "u.first_name || ' ' || u.last_name AS customer_name " +
                            "FROM orders o JOIN users u ON u.id = o.user_id " +
                            "ORDER BY o.order_date DESC"
                    );
                    ResultSet rs = stmt.executeQuery();

                    while (rs.next()) {
                        Order order = new Order(
                                rs.getInt("id"),
                                rs.getInt("user_id"),
                                rs.getTimestamp("order_date").toLocalDateTime(),
                                rs.getDouble("total_amount"),
                                rs.getString("status")
                        );
                        // Stores the customer's full name so colCustomer can display it
                        order.setCustomerName(rs.getString("customer_name"));

                        // Loads the line items so the detail panel can show them
                        PreparedStatement itemStmt = conn.prepareStatement(
                                "SELECT oi.id, oi.menu_item_id, m.name, oi.quantity, " +
                                "oi.unit_price, oi.subtotal " +
                                "FROM order_items oi " +
                                "JOIN menu_items m ON m.id = oi.menu_item_id " +
                                "WHERE oi.order_id = ?"
                        );
                        itemStmt.setInt(1, order.getId());
                        ResultSet itemRs = itemStmt.executeQuery();
                        while (itemRs.next()) {
                            order.addOrderItem(new OrderItem(
                                    itemRs.getInt("id"),
                                    order.getId(),
                                    itemRs.getInt("menu_item_id"),
                                    itemRs.getString("name"),
                                    itemRs.getInt("quantity"),
                                    itemRs.getDouble("unit_price"),
                                    itemRs.getDouble("subtotal")
                            ));
                        }
                        orders.add(order);
                    }

                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                return orders;
            }
        };

        task.setOnSucceeded(e -> {
            List<Order> orders = task.getValue();
            ordersTable.getItems().setAll(orders);
            boolean empty = orders.isEmpty();
            noOrdersLabel.setVisible(empty);
            ordersTable.setVisible(!empty);
        });

        task.setOnFailed(e ->
                showError("Load failed: " + task.getException().getMessage()));

        new Thread(task).start();
    }

    // -------------------------------------------------------------------------
    // Details
    // -------------------------------------------------------------------------

    private void showDetails(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("Order #").append(order.getId())
          .append("  —  Status: ").append(capitalise(order.getStatus())).append("\n");
        if (order.getOrderDate() != null) {
            sb.append("Date: ").append(order.getOrderDate().format(DATE_FMT)).append("\n");
        }
        sb.append("────────────────────────────────\n");

        for (OrderItem oi : order.getOrderItems()) {
            sb.append(String.format("%-22s  x%d%n", oi.getMenuItemName(), oi.getQuantity()));
            sb.append(String.format("   ₦%,.2f  (@ ₦%,.2f each)%n",
                    oi.getSubtotal(), oi.getUnitPrice()));
        }

        sb.append("────────────────────────────────\n");
        sb.append(String.format("TOTAL:  ₦%,.2f%n", order.getTotalAmount()));

        detailsArea.setText(sb.toString());
    }

    // -------------------------------------------------------------------------
    // Status update
    // -------------------------------------------------------------------------

    /** Marks the selected order as "completed" */
    @FXML
    private void handleMarkCompleted() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select an order first.");
            return;
        }
        if ("completed".equals(selected.getStatus())) {
            showError("This order is already completed.");
            return;
        }

        Task<Void> updateTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                try (Connection conn = DatabaseConnection.getConnect()) {
                    PreparedStatement stmt = conn.prepareStatement(
                            "UPDATE orders SET status = 'completed' WHERE id = ?"
                    );
                    stmt.setInt(1, selected.getId());
                    stmt.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                return null;
            }
        };

        updateTask.setOnSucceeded(e -> {
            showSuccess("Order #" + selected.getId() + " marked as completed.");
            loadOrders(); // I refresh the table
        });
        updateTask.setOnFailed(e -> showError("Update failed: " + updateTask.getException().getMessage()));

        new Thread(updateTask).start();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private String capitalise(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void showSuccess(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
