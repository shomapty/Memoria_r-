package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import helper.DatabaseConfig;
import helper.EncryptionUtil;
import helper.SceneSwitcher;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javafx.application.Platform;

public class LoginController {
    
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private Hyperlink signupLink;
    
    @FXML
    private void initialize() {
        errorLabel.setVisible(false);
    }
    
    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }
        
        try {
            User user = authenticateUser(username, password);
            if (user != null) {
                System.out.println("User authenticated successfully: " + user.getUsername());
                SceneSwitcher.setCurrentUser(user);
                
                // Use Platform.runLater to ensure UI updates happen on JavaFX Application Thread
                Platform.runLater(() -> {
                    SceneSwitcher.switchToDashboard();
                });
            } else {
                showError("Invalid username or password.");
            }
        } catch (Exception e) {
            showError("Login failed. Please try again.");
            System.err.println("Login error:");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSignupLink(ActionEvent event) {
        SceneSwitcher.switchToSignup();
    }
    
    private User authenticateUser(String username, String password) {
        try {
            Connection conn = DatabaseConfig.getConnection();
            String sql = "SELECT * FROM users WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (EncryptionUtil.verifyPassword(password, storedHash)) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setPasswordHash(storedHash);
                    user.setCreatedAt(rs.getTimestamp("created_at"));
                    return user;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
