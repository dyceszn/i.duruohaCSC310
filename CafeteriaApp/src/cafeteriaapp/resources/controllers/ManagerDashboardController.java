package cafeteriaapp.resources.controllers;

import cafeteriaapp.Cart;
import cafeteriaapp.SceneManager;
import cafeteriaapp.Session;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Paint;

    /**
     * Controls the manager dashboard shell.
     * Swaps sub-views into the center pane and highlights the active nav icon.
     */
public class ManagerDashboardController implements Initializable {

    @FXML private Pane centerPane;
    @FXML private FontAwesomeIconView menuMgmtBtn;
    @FXML private FontAwesomeIconView ordersMgmtBtn;
    @FXML private FontAwesomeIconView logoutBtn;

    private FontAwesomeIconView activeBtn = null;

    private static final String ACTIVE   = "#FFFFFF";
    private static final String INACTIVE = "#888888";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Opens the menu management view by default
        loadView("ManagerMenuView.fxml");
        setActiveButton(menuMgmtBtn);
    }

    // -------------------------------------------------------------------------
    // Navigation
    // -------------------------------------------------------------------------

    @FXML
    private void handleMenuMgmtBtn(MouseEvent event) {
        loadView("ManagerMenuView.fxml");
        setActiveButton(menuMgmtBtn);
    }

    @FXML
    private void handleOrdersMgmtBtn(MouseEvent event) {
        loadView("ManagerOrdersView.fxml");
        setActiveButton(ordersMgmtBtn);
    }

    /** Logs the manager out, clears the session and returns to the login screen */
    @FXML
    private void handleLogout(MouseEvent event) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Log out of the manager dashboard?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Logout");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                Session.getInstance().logout();
                Cart.getInstance().clear();
                SceneManager.clearAllCache();
                try {
                    SceneManager.switchTo("resources/views/login.fxml", false);
                } catch (IOException ex) {
                    Logger.getLogger(ManagerDashboardController.class.getName())
                          .log(Level.SEVERE, null, ex);
                }
            }
        });
    }

    // -------------------------------------------------------------------------
    // View loader
    // -------------------------------------------------------------------------

    /**
     * Loads the given FXML sub-view fresh each time so the controller's
     * initialize() always runs with up-to-date data.
     */
    private void loadView(String fxmlFile) {
        try {
            Parent view = FXMLLoader.load(
                    getClass().getResource("../views/" + fxmlFile)
            );
            centerPane.getChildren().setAll(view);

            if (view instanceof Region region) {
                region.prefWidthProperty().bind(centerPane.widthProperty());
                region.prefHeightProperty().bind(centerPane.heightProperty());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // Active button highlight
    // -------------------------------------------------------------------------

    private void setActiveButton(FontAwesomeIconView btn) {
        if (activeBtn != null) activeBtn.setFill(Paint.valueOf(INACTIVE));
        if (btn != null)       btn.setFill(Paint.valueOf(ACTIVE));
        activeBtn = btn;
    }
}
