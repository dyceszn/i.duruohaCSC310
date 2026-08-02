package cafeteriaapp;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

/**
 * manages top-level scene switching for the application.
 * optionally caches loaded FXML roots so switching back to stable screens
 * (like the dashboard) is instant.  Views that need fresh data every visit
 * (menu, cart) should pass useCache = false.
 */
public class SceneManager {

    private static Stage primaryStage;

    // keeps previously loaded roots here to avoid re-parsing FXML
    private static final Map<String, Parent> cache = new HashMap<>();

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    /**
     * switches to the given FXML path, caching the result by default.
     * All paths are relative to the cafeteriaapp package root.
     */
    public static void switchTo(String fxmlPath, boolean resizable) throws IOException {
        switchTo(fxmlPath, resizable, true);
    }

    /**
     * switches to the given FXML path.
     * When useCache is false I always reload the FXML so the controller's
     * initialize() runs fresh - important for data-driven views like the menu.
     */
    public static void switchTo(String fxmlPath, boolean resizable, boolean useCache) throws IOException {
        Parent root;

        if (useCache && cache.containsKey(fxmlPath)) {
            // reuses the already-loaded root for stable screens
            root = cache.get(fxmlPath);
        } else {
            // loads (or reload) the FXML from disk
            root = FXMLLoader.load(SceneManager.class.getResource(fxmlPath));
            if (useCache) {
                cache.put(fxmlPath, root);
            }
        }

        primaryStage.setResizable(resizable);
        primaryStage.getScene().setRoot(root);
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
    }

    /** removes a single entry from the cache so the next visit reloads it */
    public static void clearCache(String fxmlPath) {
        cache.remove(fxmlPath);
    }

    /** wipes the entire cache — useful after logout */
    public static void clearAllCache() {
        cache.clear();
    }
}
