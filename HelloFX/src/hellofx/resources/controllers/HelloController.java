package hellofx.resources.controllers;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;


public class HelloController implements Initializable {

    @FXML
    private TextField userNameTextField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private TextField passwordVisible;
    
    @FXML
    private Button loginBtn;
    
    @FXML
    private FontAwesomeIconView eyeIcon;
    
    private boolean isPasswordVisible = false;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        // Keep both fields in sync at all times
        passwordVisible.textProperty().bindBidirectional(passwordField.textProperty());
    }
    
    
    @FXML
    private void togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible;

        if (isPasswordVisible) {
            // Show plain text field, hide password field
            passwordVisible.setVisible(true);
            passwordVisible.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            eyeIcon.setGlyphName(FontAwesomeIcon.EYE_SLASH.name());
        } else {
            // Restore password field
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            passwordVisible.setVisible(false);
            passwordVisible.setManaged(false);
            eyeIcon.setGlyphName(FontAwesomeIcon.EYE.name());
        }
    }
    @FXML
    private void handleLogin(ActionEvent event) {

        String email = this.userNameTextField.getText();
        String password = this.passwordField.getText();

        try {
            Connection connection = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/paucafe", "postgres", "root");

            PreparedStatement ps = connection.prepareStatement("SELECT * FROM users WHERE email = ?;");

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String retrievedPassword = rs.getString("email");

                if (retrievedPassword.equals(password)) {
                    
                }
            }

        } catch (SQLException ex) {
            Logger.getLogger(HelloController.class.getName()).log(Level.SEVERE, null, ex);
        }

    }
}