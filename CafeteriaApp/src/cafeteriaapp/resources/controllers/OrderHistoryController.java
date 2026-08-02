package cafeteriaapp.resources.controllers;

import cafeteriaapp.DatabaseConnection;
import cafeteriaapp.Order;
import cafeteriaapp.OrderItem;
import cafeteriaapp.Session;
import cafeteriaapp.User;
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
     * Controls the Order History tab inside the customer dashboard.
     * Fetches all past orders for the logged-in user and displays them in a table.
     * Clicking a row shows the itemised breakdown.
     */
public class OrderHistoryController implements Initializable {

    @FXML private TableView<Order>             ordersTable;
    @FXML private TableColumn<Order, Integer>  colOrderId;
    @FXML private TableColumn<Order, String>   colDate;
    @FXML private TableColumn<Order, Integer>  colItems;
    @FXML private TableColumn<Order, String>   colTotal;
    @FXML private TableColumn<Order, String>   colStatus;
    @FXML private TextArea                     detailsArea;
    @FXML private Label                        noOrdersLabel;

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTableColumns();
        loadOrders();

        // Shows order details when the user clicks a row
        ordersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldOrder, newOrder) -> {
                    if (newOrder != null) {
                        showOrderDetails(newOrder);
                    }
                }
        );
    }

    // -------------------------------------------------------------------------
    // Table setup
    // -------------------------------------------------------------------------

    private void setupTableColumns() {
        // Maps each column to the appropriate property on the Order model
        colOrderId.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getId()).asObject());

        colDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getOrderDate() != null
                        ? data.getValue().getOrderDate().format(DATE_FMT)
                        : "—"));

        colItems.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getOrderItems().size()).asObject());

        colTotal.setCellValueFactory(data ->
                new SimpleStringProperty("₦" + String.format("%,.2f", data.getValue().getTotalAmount())));

        colStatus.setCellValueFactory(data ->
                new SimpleStringProperty(capitalise(data.getValue().getStatus())));
    }

    // -------------------------------------------------------------------------
    // Data loading
    // -------------------------------------------------------------------------

    /** Loads all orders (with their line items) for the current user from the DB */
    private void loadOrders() {
        User user = Session.getInstance().getCurrentUser();
        if (user == null) return;

        Task<List<Order>> loadTask = new Task<>() {
            @Override
            protected List<Order> call() throws Exception {
                List<Order> orders = new ArrayList<>();
                try (Connection conn = DatabaseConnection.getConnect()) {

                    // Fetches the order headers
                    PreparedStatement stmt = conn.prepareStatement(
                            "SELECT id, order_date, total_amount, status " +
                            "FROM orders WHERE user_id = ? ORDER BY order_date DESC"
                    );
                    stmt.setInt(1, user.getId());
                    ResultSet rs = stmt.executeQuery();

                    while (rs.next()) {
                        Order order = new Order(
                                rs.getInt("id"),
                                user.getId(),
                                rs.getTimestamp("order_date").toLocalDateTime(),
                                rs.getDouble("total_amount"),
                                rs.getString("status")
                        );

                        // Also loads the line items for each order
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

        loadTask.setOnSucceeded(e -> {
            List<Order> orders = loadTask.getValue();
            ordersTable.getItems().setAll(orders);

            boolean empty = orders.isEmpty();
            noOrdersLabel.setVisible(empty);
            ordersTable.setVisible(!empty);
        });

        loadTask.setOnFailed(e ->
                new Alert(Alert.AlertType.ERROR,
                        "Could not load orders: " + loadTask.getException().getMessage(),
                        ButtonType.OK).showAndWait()
        );

        new Thread(loadTask).start();
    }

    // -------------------------------------------------------------------------
    // Detail view
    // -------------------------------------------------------------------------

    /** Fills the details text area with the itemised breakdown of the selected order */
    private void showOrderDetails(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("Order #").append(order.getId())
          .append("  —  ").append(order.getOrderDate().format(DATE_FMT)).append("\n");
        sb.append("Status: ").append(capitalise(order.getStatus())).append("\n");
        sb.append("─────────────────────────────────\n");

        for (OrderItem oi : order.getOrderItems()) {
            sb.append(String.format("%-22s  x%d%n", oi.getMenuItemName(), oi.getQuantity()));
            sb.append(String.format("   ₦%,.2f  (@ ₦%,.2f each)%n",
                    oi.getSubtotal(), oi.getUnitPrice()));
        }

        sb.append("─────────────────────────────────\n");
        sb.append(String.format("TOTAL:  ₦%,.2f%n", order.getTotalAmount()));

        detailsArea.setText(sb.toString());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private String capitalise(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
