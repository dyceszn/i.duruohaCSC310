package cafeteriaapp;

/**
 * represents a single item on the cafeteria menu.
 * loaded from the menu_items table in the database.
 */
public class MenuItem {

    private int    id;
    private String name;
    private String category;      // 'Drinks', 'Main Meal', 'Swallow', 'Protein', 'Snacks'
    private double price;
    private int    quantityInStock;
    private String description;
    private String imagePath;     // filename only, e.g. "soft_drink.png"

    public MenuItem(int id, String name, String category, double price,
                    int quantityInStock, String description, String imagePath) {
        this.id              = id;
        this.name            = name;
        this.category        = category;
        this.price           = price;
        this.quantityInStock = quantityInStock;
        this.description     = description;
        this.imagePath       = imagePath;
    }

    // --- Getters ---

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantityInStock() {
        return quantityInStock;
    }

    public String getDescription() {
        return description;
    }

    public String getImagePath() {
        return imagePath;
    }

    // --- Setters ---

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    /** update stock after a manager edits it or after an order is placed */
    public void setQuantityInStock(int quantityInStock) {
        this.quantityInStock = quantityInStock;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public String toString() {
        return name; // convenient for ComboBox display
    }
}
