package cafeteriaapp.resources.controllers;

import cafeteriaapp.Cart;
import cafeteriaapp.DatabaseConnection;
import cafeteriaapp.MenuItem;
import cafeteriaapp.SceneManager;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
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
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;

    /**
     * Controls the full-page menu browser.
     * Loads all menu items from the database, lets the user filter by category
     * or search by name, and handles adding items to the Cart singleton.
     */
public class MenuController implements Initializable {

    @FXML private VBox      menuListContainer;
    @FXML private TextField searchField;
    @FXML private HBox      categoryFilterBox;   // row of category buttons
    @FXML private Label     cartCountLabel;       // shows how many items are in cart

    // Holds all items fetched from the DB so filtering works without re-querying
    private final List<MenuItem> allItems = new ArrayList<>();

    // Tracks which category is currently selected; empty string means "All"
    private String selectedCategory = "";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        buildCategoryButtons();
        loadMenuFromDatabase();

        // I update the cart badge whenever the user comes back to the menu
        refreshCartCount();
    }

    // -------------------------------------------------------------------------
    // Data loading
    // -------------------------------------------------------------------------

    /** Fetches all menu items from the database on a background thread */
    private void loadMenuFromDatabase() {
        Task<List<MenuItem>> loadTask = new Task<>() {
            @Override
            protected List<MenuItem> call() throws Exception {
                List<MenuItem> items = new ArrayList<>();
                try (Connection conn = DatabaseConnection.getConnect()) {
                    PreparedStatement stmt = conn.prepareStatement(
                            "SELECT id, name, category, price, quantity_in_stock, " +
                            "description, image FROM menu_items ORDER BY category, name"
                    );
                    ResultSet rs = stmt.executeQuery();
                    while (rs.next()) {
                        items.add(new MenuItem(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("category"),
                                rs.getDouble("price"),
                                rs.getInt("quantity_in_stock"),
                                rs.getString("description"),
                                rs.getString("image")
                        ));
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                return items;
            }
        };

        loadTask.setOnSucceeded(e -> {
            allItems.clear();
            allItems.addAll(loadTask.getValue());
            applyFilters(); // Renders the first time with no filter active
        });

        loadTask.setOnFailed(e -> {
            showError("Could not load menu: " + loadTask.getException().getMessage());
        });

        new Thread(loadTask).start();
    }

    // -------------------------------------------------------------------------
    // Filtering and searching
    // -------------------------------------------------------------------------

    /**
     * Builds the row of category filter buttons dynamically.
     * "All" resets the filter; each category name filters to that group.
     */
    private void buildCategoryButtons() {
        String[] categories = {"All", "Drinks", "Main Meal", "Swallow", "Protein", "Snacks"};
        categoryFilterBox.getChildren().clear();

        for (String cat : categories) {
            Button btn = new Button(cat);
            btn.getStyleClass().add("category-btn");
            if (cat.equals("All")) {
                btn.getStyleClass().add("category-btn-active");
            }
            btn.setOnAction(e -> {
                // Deactivates all buttons, then activates the clicked one
                categoryFilterBox.getChildren().forEach(node -> {
                    if (node instanceof Button b) {
                        b.getStyleClass().remove("category-btn-active");
                    }
                });
                btn.getStyleClass().add("category-btn-active");

                selectedCategory = cat.equals("All") ? "" : cat;
                applyFilters();
            });
            categoryFilterBox.getChildren().add(btn);
        }
    }

    /**
     * Applies both the active category filter and the current search text,
     * then re-renders the visible list.
     */
    private void applyFilters() {
        String query = searchField != null ? searchField.getText().trim().toLowerCase() : "";
        List<MenuItem> filtered = new ArrayList<>();

        for (MenuItem item : allItems) {
            boolean matchesCategory = selectedCategory.isEmpty()
                    || item.getCategory().equals(selectedCategory);
            boolean matchesSearch   = query.isEmpty()
                    || item.getName().toLowerCase().contains(query);
            if (matchesCategory && matchesSearch) {
                filtered.add(item);
            }
        }
        renderItems(filtered);
    }

    /** Called every time the user types in the search box */
    @FXML
    private void handleSearch() {
        applyFilters();
    }

    // -------------------------------------------------------------------------
    // Rendering
    // -------------------------------------------------------------------------

    private void renderItems(List<MenuItem> items) {
        menuListContainer.getChildren().clear();

        if (items.isEmpty()) {
            Label empty = new Label("No items match your search.");
            empty.getStyleClass().add("empty-label");
            empty.setMaxWidth(Double.MAX_VALUE);
            empty.setAlignment(Pos.CENTER);
            menuListContainer.getChildren().add(empty);
            return;
        }

        // Groups items by category so similar items appear together
        String currentCategory = null;
        for (MenuItem item : items) {
            if (!item.getCategory().equals(currentCategory)) {
                currentCategory = item.getCategory();
                Label header = new Label(currentCategory);
                header.getStyleClass().add("category-header");
                menuListContainer.getChildren().add(header);
            }
            menuListContainer.getChildren().add(buildCard(item));
        }
    }

    /** Builds a single menu item card with image, name, description, and Add button */
    private VBox buildCard(MenuItem item) {
        VBox wrapper = new VBox();
        wrapper.getStyleClass().add("menu-item-wrapper");

        HBox card = new HBox(14);
        card.getStyleClass().add("menu-item-card");
        card.setAlignment(Pos.CENTER_LEFT);

        // --- Image ---
        StackPane imageBox = new StackPane();
        imageBox.getStyleClass().add("item-image-container");
        imageBox.setMinSize(72, 72);
        imageBox.setMaxSize(72, 72);

        ImageView imageView = new ImageView();
        imageView.setFitWidth(72);
        imageView.setFitHeight(72);
        imageView.setPreserveRatio(true);
        imageView.getStyleClass().add("menu-item-image");

        try {
            // Looks for the image file inside the images resource folder
            URL imageUrl = getClass().getResource("../images/" + item.getImagePath());
            if (imageUrl != null) {
                imageView.setImage(new Image(imageUrl.toExternalForm(), true));
            }
        } catch (Exception ignored) {
            // Leaves the placeholder background visible if the image is missing
        }
        imageBox.getChildren().add(imageView);

        // --- Info column ---
        VBox info = new VBox(3);
        info.getStyleClass().add("item-info");
        HBox.setHgrow(info, Priority.ALWAYS);

        Label nameLabel = new Label(item.getName());
        nameLabel.getStyleClass().add("item-name");
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(200);

        Label descLabel = new Label(item.getDescription());
        descLabel.getStyleClass().add("item-description");
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(200);

        Label stockLabel = new Label(item.getQuantityInStock() > 0
                ? "In stock: " + item.getQuantityInStock()
                : "Out of stock");
        stockLabel.getStyleClass().add(item.getQuantityInStock() > 0
                ? "item-quantity" : "item-out-of-stock");

        info.getChildren().addAll(nameLabel, descLabel, stockLabel);

        // --- Right column: price + Add button ---
        VBox rightCol = new VBox(6);
        rightCol.setAlignment(Pos.CENTER_RIGHT);

        Label priceLabel = new Label("₦" + String.format("%,.2f", item.getPrice()));
        priceLabel.getStyleClass().add("item-price");

        Button addBtn = new Button("Add  +");
        addBtn.getStyleClass().add("add-btn");
        addBtn.setDisable(item.getQuantityInStock() <= 0);

        // Handles the Add to Cart click here in a lambda
        addBtn.setOnAction(e -> handleAddToCart(item));

        rightCol.getChildren().addAll(priceLabel, addBtn);

        card.getChildren().addAll(imageBox, info, rightCol);
        wrapper.getChildren().add(card);
        return wrapper;
    }

    // -------------------------------------------------------------------------
    // Cart actions
    // -------------------------------------------------------------------------

    /**
     * Adds the selected item to the Cart singleton and updates the cart badge.
     * Adds 1 quantity each click; the user can adjust the amount in the Cart view.
     */
    private void handleAddToCart(MenuItem item) {
        Cart.getInstance().addItem(item, 1);
        refreshCartCount();

        // Gives brief visual feedback to confirm the item was added
        showInfo(item.getName() + " added to cart!");
    }

    /** Updates the cart badge in the header to reflect the current item count */
    private void refreshCartCount() {
        if (cartCountLabel != null) {
            int count = Cart.getInstance().getTotalItemCount();
            cartCountLabel.setText(count > 0 ? String.valueOf(count) : "");
            cartCountLabel.setVisible(count > 0);
        }
    }

    // -------------------------------------------------------------------------
    // Navigation
    // -------------------------------------------------------------------------

    /** Takes the user back to the customer dashboard */
    @FXML
    private void handleBack() {
        try {
            SceneManager.switchTo("resources/views/dashboard.fxml", true);
        } catch (IOException ex) {
            Logger.getLogger(MenuController.class.getName())
                  .log(Level.SEVERE, null, ex);
        }
    }

    /** Opens the cart / checkout view */
    @FXML
    private void handleViewCart() {
        try {
            // Does not cache the cart so it always shows the latest items
            SceneManager.switchTo("resources/views/cart-view.fxml", false, false);
        } catch (IOException ex) {
            Logger.getLogger(MenuController.class.getName())
                  .log(Level.SEVERE, null, ex);
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void showInfo(String msg) {
        // Uses a small non-blocking notification style alert
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.setTitle("Cart");
        alert.show(); // non-blocking so the menu stays visible
    }
}
