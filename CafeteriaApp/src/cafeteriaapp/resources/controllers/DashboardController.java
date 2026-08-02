package cafeteriaapp.resources.controllers;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Paint;

    /**
     * Controls the customer dashboard shell.
     * Swaps sub-views into the center pane when the user clicks the
     * bottom navigation icons, and keeps track of which icon is active.
     */
public class DashboardController implements Initializable {

    @FXML private Pane centerPane;

    // References each icon to highlight the active one
    @FXML private FontAwesomeIconView homeBtn;
    @FXML private FontAwesomeIconView walletBtn;
    @FXML private FontAwesomeIconView ordersBtn;
    @FXML private FontAwesomeIconView profileBtn;

    // Tracks the currently highlighted icon
    private FontAwesomeIconView activeBtn = null;

    private static final String ACTIVE_COLOUR   = "#FFFFFF";
    private static final String INACTIVE_COLOUR = "#888888";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Starts on the Home tab
        loadView("home-view.fxml");
        setActiveButton(homeBtn);
    }

    // -------------------------------------------------------------------------
    // Navigation handlers
    // -------------------------------------------------------------------------

    @FXML
    private void handleHomeBtn(MouseEvent event) {
        loadView("home-view.fxml");
        setActiveButton(homeBtn);
    }

    @FXML
    private void handleWalletBtn(MouseEvent event) {
        loadView("wallet-view.fxml");
        setActiveButton(walletBtn);
    }

    @FXML
    private void handleOrdersBtn(MouseEvent event) {
        loadView("ReportsView.fxml");
        setActiveButton(ordersBtn);
    }

    @FXML
    private void handleProfileBtn(MouseEvent event) {
        loadView("ProfileView.fxml");
        setActiveButton(profileBtn);
    }

    // -------------------------------------------------------------------------
    // View loader
    // -------------------------------------------------------------------------

    /**
     * Loads the given FXML file from the views folder and places it in the
     * center pane. Always loads a fresh instance so each controller's
     * initialize() runs and fetches up-to-date data.
     */
    private void loadView(String fxmlFile) {
        try {
            Parent view = FXMLLoader.load(
                    getClass().getResource("../views/" + fxmlFile)
            );
            centerPane.getChildren().setAll(view);

            // Stretches the loaded view to fill the pane
            if (view instanceof Region region) {
                region.prefWidthProperty().bind(centerPane.widthProperty());
                region.prefHeightProperty().bind(centerPane.heightProperty());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // Active button highlighting
    // -------------------------------------------------------------------------

    private void setActiveButton(FontAwesomeIconView btn) {
        if (activeBtn != null) {
            activeBtn.setFill(Paint.valueOf(INACTIVE_COLOUR));
        }
        if (btn != null) {
            btn.setFill(Paint.valueOf(ACTIVE_COLOUR));
        }
        activeBtn = btn;
    }
}
