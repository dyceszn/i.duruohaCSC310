package cafeteriaapp;

import java.util.ArrayList;
import java.util.List;

/**
 * Singleton that holds the customer's current cart contents.
 * Because I am a singleton, the cart persists while switching between the
 * Menu view and Cart view without needing to pass data explicitly.
 */
public class Cart {

    // Single instance shared across the whole application
    private static final Cart instance = new Cart();

    // The list of items the customer has added
    private final List<CartItem> items = new ArrayList<>();

    private Cart() {}

    /** return the single Cart instance */
    public static Cart getInstance() {
        return instance;
    }

    /**
     * add a menu item to the cart.
     * If the item is already present, increase its quantity instead of
     * adding a duplicate line.
     */
    public void addItem(MenuItem menuItem, int quantity) {
        for (CartItem existing : items) {
            if (existing.getMenuItem().getId() == menuItem.getId()) {
                existing.setQuantity(existing.getQuantity() + quantity);
                return;
            }
        }
        items.add(new CartItem(menuItem, quantity));
    }

    /** remove the cart line that belongs to the given menu item id */
    public void removeItem(int menuItemId) {
        items.removeIf(ci -> ci.getMenuItem().getId() == menuItemId);
    }

    /**
     * update the quantity of a specific item.
     * If the new quantity is 0 or less, remove the item entirely.
     */
    public void updateQuantity(int menuItemId, int newQuantity) {
        if (newQuantity <= 0) {
            removeItem(menuItemId);
            return;
        }
        for (CartItem ci : items) {
            if (ci.getMenuItem().getId() == menuItemId) {
                ci.setQuantity(newQuantity);
                return;
            }
        }
    }

    /** return the running total across all cart lines */
    public double getTotal() {
        double total = 0;
        for (CartItem ci : items) {
            total += ci.getSubtotal();
        }
        return total;
    }

    /** return the number of individual items (sum of all quantities) */
    public int getTotalItemCount() {
        int count = 0;
        for (CartItem ci : items) {
            count += ci.getQuantity();
        }
        return count;
    }

    /** return a copy of the items list so callers cannot modify my internals */
    public List<CartItem> getItems() {
        return new ArrayList<>(items);
    }

    /** check whether the cart is empty */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** clear all items — called after a successful order is placed */
    public void clear() {
        items.clear();
    }
}
