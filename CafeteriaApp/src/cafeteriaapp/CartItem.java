package cafeteriaapp;

/**
 * represents one line in the customer's shopping cart.
 * pair a MenuItem with the quantity the customer wants to order.
 */
public class CartItem {

    private MenuItem menuItem;
    private int      quantity;

    public CartItem(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = quantity;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /** calculate the cost for this line: price × quantity */
    public double getSubtotal() {
        return menuItem.getPrice() * quantity;
    }
}
