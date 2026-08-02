package cafeteriaapp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * represents a completed customer order.
 * corresponds to one row in the orders table, plus its related order_items rows.
 */
public class Order {

    private int             id;
    private int             userId;
    private String          customerName; // I stored this for manager views
    private LocalDateTime   orderDate;
    private double          totalAmount;
    private String          status;     // 'pending', 'completed', 'cancelled'
    private List<OrderItem> orderItems;

    public Order(int id, int userId, LocalDateTime orderDate,
                 double totalAmount, String status) {
        this.id           = id;
        this.userId       = userId;
        this.orderDate    = orderDate;
        this.totalAmount  = totalAmount;
        this.status       = status;
        this.orderItems   = new ArrayList<>();
        this.customerName = "";
    }

    // --- Getters ---

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    // --- Setters ---

    public void setStatus(String status) {
        this.status = status;
    }

    /** I set this so the manager dashboard can display the customer's full name */
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /** add a line (item) to this order */
    public void addOrderItem(OrderItem item) {
        orderItems.add(item);
    }
}
