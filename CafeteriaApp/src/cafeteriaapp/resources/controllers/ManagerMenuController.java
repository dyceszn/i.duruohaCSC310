package cafeteriaapp.resources.controllers;

import cafeteriaapp.DatabaseConnection;
import cafeteriaapp.MenuItem;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

    /**
     * Controls the Menu Management sub-view in the manager dashboard.
     * Lets the manager view all menu items, add new ones, edit existing ones,
     * and delete items. Highlights low-stock rows (fewer than 5 units).
     */
public class ManagerMenuController implements Initializable {

    // --- Table ---
    @FXML private TableView<MenuItem>            itemsTable;
    @FXML private TableColumn<MenuItem, Integer> colId;
    @FXML private TableColumn<MenuItem, String>  colName;
    @FXML private TableColumn<MenuItem, String>  colCategory;
    @FXML private TableColumn<MenuItem, String>  colPrice;
    @FXML private TableColumn<MenuItem, Integer> colStock;
    @FXML private TableColumn<MenuItem, String>  colDescription;

    // --- Form fields ---
    @FXML private TextField  nameField;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private TextField  priceField;
    @FXML private TextField  stockField;
    @FXML private TextArea   descriptionArea;
    @FXML private TextField  imageField;
    @FXML private Label      formTitleLabel;

    // Tracks whether the form is in "add" or "edit" mode
    private boolean editMode = false;
    private int     editingId = -1;

    private static final int LOW_STOCK_THRESHOLD = 5;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTable();
        setupCategoryCombo();
        loadItems();

        // Populates the form when the user clicks a row
        itemsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, selected) -> {
                    if (selected != null) populateForm(selected);
                }
        );
    }

    // -------------------------------------------------------------------------
    // Table setup
    // -------------------------------------------------------------------------

    private void setupTable() {
        colId.setCellValueFactory(d ->
                new SimpleIntegerProperty(d.getValue().getId()).asObject());
        colName.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getName()));
        colCategory.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getCategory()));
        colPrice.setCellValueFactory(d ->
                new SimpleStringProperty("₦" + String.format("%,.2f", d.getValue().getPrice())));
        colStock.setCellValueFactory(d ->
                new SimpleIntegerProperty(d.getValue().getQuantityInStock()).asObject());
        colDescription.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getDescription()));

        // Colours low-stock rows in red so the manager can spot them quickly
        itemsTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(MenuItem item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null && item.getQuantityInStock() < LOW_STOCK_THRESHOLD) {
                    setStyle("-fx-background-color: #ffe0e0;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void setupCategoryCombo() {
        categoryCombo.getItems().addAll(
                "Drinks", "Main Meal", "Swallow", "Protein", "Snacks"
        );
    }

    // -------------------------------------------------------------------------
    // Data loading
    // -------------------------------------------------------------------------

    private void loadItems() {
        Task<List<MenuItem>> task = new Task<>() {
            @Override
            protected List<MenuItem> call() throws Exception {
                List<MenuItem> list = new ArrayList<>();
                try (Connection conn = DatabaseConnection.getConnect()) {
                    PreparedStatement stmt = conn.prepareStatement(
                            "SELECT id, name, category, price, quantity_in_stock, " +
                            "description, image FROM menu_items ORDER BY category, name"
                    );
                    ResultSet rs = stmt.executeQuery();
                    while (rs.next()) {
                        list.add(new MenuItem(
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
                return list;
            }
        };

        task.setOnSucceeded(e -> itemsTable.getItems().setAll(task.getValue()));
        task.setOnFailed(e -> showError("Load failed: " + task.getException().getMessage()));

        new Thread(task).start();
    }

    // -------------------------------------------------------------------------
    // Form helpers
    // -------------------------------------------------------------------------

    /** Fills in the form fields when a row is clicked so the manager can edit it */
    private void populateForm(MenuItem item) {
        editMode   = true;
        editingId  = item.getId();
        formTitleLabel.setText("Edit Item");

        nameField.setText(item.getName());
        categoryCombo.setValue(item.getCategory());
        priceField.setText(String.valueOf(item.getPrice()));
        stockField.setText(String.valueOf(item.getQuantityInStock()));
        descriptionArea.setText(item.getDescription());
        imageField.setText(item.getImagePath());
    }

    /** Clears all form fields and switches back to "add new" mode */
    @FXML
    private void handleNewItem() {
        editMode  = false;
        editingId = -1;
        formTitleLabel.setText("Add New Item");
        nameField.clear();
        categoryCombo.setValue(null);
        priceField.clear();
        stockField.clear();
        descriptionArea.clear();
        imageField.clear();
        itemsTable.getSelectionModel().clearSelection();
    }

    // -------------------------------------------------------------------------
    // CRUD operations
    // -------------------------------------------------------------------------

    /**
     * Saves the form data.
     * In add mode inserts a new row; in edit mode updates the existing one.
     */
    @FXML
    private void handleSave() {
        // Validates the required fields before touching the DB
        String name     = nameField.getText().trim();
        String category = categoryCombo.getValue();
        String priceStr = priceField.getText().trim();
        String stockStr = stockField.getText().trim();

        if (name.isEmpty() || category == null || priceStr.isEmpty() || stockStr.isEmpty()) {
            showError("Please fill in Name, Category, Price, and Stock.");
            return;
        }

        double price;
        int    stock;
        try {
            price = Double.parseDouble(priceStr);
            stock = Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            showError("Price must be a number and Stock must be a whole number.");
            return;
        }

        if (price <= 0 || stock < 0) {
            showError("Price must be positive and Stock cannot be negative.");
            return;
        }

        String description = descriptionArea.getText().trim();
        String image       = imageField.getText().trim();

        Task<Void> saveTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                try (Connection conn = DatabaseConnection.getConnect()) {
                    if (editMode) {
                        // Updates the existing item
                        PreparedStatement stmt = conn.prepareStatement(
                                "UPDATE menu_items SET name=?, category=?, price=?, " +
                                "quantity_in_stock=?, description=?, image=? WHERE id=?"
                        );
                        stmt.setString(1, name);
                        stmt.setString(2, category);
                        stmt.setDouble(3, price);
                        stmt.setInt(4, stock);
                        stmt.setString(5, description);
                        stmt.setString(6, image);
                        stmt.setInt(7, editingId);
                        stmt.executeUpdate();
                    } else {
                        // Inserts a new item
                        PreparedStatement stmt = conn.prepareStatement(
                                "INSERT INTO menu_items (name, category, price, quantity_in_stock, " +
                                "description, image) VALUES (?, ?, ?, ?, ?, ?)",
                                Statement.RETURN_GENERATED_KEYS
                        );
                        stmt.setString(1, name);
                        stmt.setString(2, category);
                        stmt.setDouble(3, price);
                        stmt.setInt(4, stock);
                        stmt.setString(5, description);
                        stmt.setString(6, image);
                        stmt.executeUpdate();
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                return null;
            }
        };

        saveTask.setOnSucceeded(e -> {
            showSuccess(editMode ? "Item updated." : "Item added.");
            handleNewItem(); // Resets the form
            loadItems();     // Reloads the table to show the change
        });
        saveTask.setOnFailed(e -> showError("Save failed: " + saveTask.getException().getMessage()));

        new Thread(saveTask).start();
    }

    /** Deletes the selected item after asking for confirmation */
    @FXML
    private void handleDelete() {
        MenuItem selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select an item to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + selected.getName() + "\"? This cannot be undone.",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirm Delete");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.YES) return;

            Task<Void> deleteTask = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    try (Connection conn = DatabaseConnection.getConnect()) {
                        PreparedStatement stmt = conn.prepareStatement(
                                "DELETE FROM menu_items WHERE id = ?"
                        );
                        stmt.setInt(1, selected.getId());
                        stmt.executeUpdate();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    return null;
                }
            };

            deleteTask.setOnSucceeded(e -> {
                showSuccess("Item deleted.");
                handleNewItem();
                loadItems();
            });
            deleteTask.setOnFailed(e -> showError("Delete failed: " + deleteTask.getException().getMessage()));

            new Thread(deleteTask).start();
        });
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
