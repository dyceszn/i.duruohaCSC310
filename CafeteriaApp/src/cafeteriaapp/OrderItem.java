package cafeteriaapp;

/**
 * represents a single line item within an order.
 * corresponds to one row in the order_items table.
 */
public class OrderItem {

    private int    id;
    private int    orderId;
    private int    menuItemId;
    private String menuItemName;  // I stored the name for display purposes
    private int    quantity;
    private double unitPrice;
    private double subtotal;

    public OrderItem(int id, int orderId, int menuItemId,
                     String menuItemName, int quantity,
                     double unitPrice, double subtotal) {
        this.id           = id;
        this.orderId      = orderId;
        this.menuItemId   = menuItemId;
        this.menuItemName = menuItemName;
        this.quantity     = quantity;
        this.unitPrice    = unitPrice;
        this.subtotal     = subtotal;
    }

    // --- Getters ---

    public int getId() {
        return id;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getMenuItemId() {
        return menuItemId;
    }

    public String getMenuItemName() {
        return menuItemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getSubtotal() {
        return subtotal;
    }
}
