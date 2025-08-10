package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.web.HTMLEditor;
import javafx.stage.FileChooser;
import javafx.event.ActionEvent;
import helper.DatabaseConfig;
import helper.EncryptionUtil;
import helper.SceneSwitcher;
import model.Entry;

import javax.crypto.SecretKey;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class NewEntryController {
    
    @FXML private TextField titleField;
    @FXML private HTMLEditor contentEditor;
    @FXML private TextField tagsField;
    @FXML private ImageView photoImageView;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Button addPhotoButton;
    @FXML private Button removePhotoButton;
    @FXML private Label statusLabel;
    
    private String currentPhotoPath;
    
    @FXML
    private void initialize() {
        System.out.println("Initializing New Entry scene...");
        statusLabel.setVisible(false);
        removePhotoButton.setVisible(false);
        
        // Set up rich text editor
        contentEditor.setHtmlText("");
        
        // Verify user is logged in
        if (SceneSwitcher.getCurrentUser() == null) {
            System.err.println("Warning: No user logged in for New Entry!");
        } else {
            System.out.println("New Entry initialized for user: " + SceneSwitcher.getCurrentUser().getUsername());
        }
    }
    
    @FXML
    private void handleSave(ActionEvent event) {
        System.out.println("Save button clicked in New Entry");
        String title = titleField.getText().trim();
        String content = contentEditor.getHtmlText();
        String tags = tagsField.getText().trim();
        
        if (title.isEmpty()) {
            showStatus("Please enter a title.", false);
            return;
        }
        
        if (SceneSwitcher.getCurrentUser() == null) {
            showStatus("Error: No user logged in.", false);
            return;
        }
        
        try {
            // Encrypt content
            SecretKey key = EncryptionUtil.getKeyFromPassword(SceneSwitcher.getCurrentUser().getUsername());
            String encryptedContent = EncryptionUtil.encrypt(content, key);
            
            createEntry(title, encryptedContent, tags);
            showStatus("Entry saved successfully!", true);
            
            // Wait a moment then go back to dashboard
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    javafx.application.Platform.runLater(() -> {
                        SceneSwitcher.switchToDashboard();
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
            
        } catch (Exception e) {
            showStatus("Failed to save entry.", false);
            System.err.println("Error saving entry:");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleCancel(ActionEvent event) {
        System.out.println("Cancel button clicked in New Entry");
        try {
            SceneSwitcher.switchToDashboard();
        } catch (Exception e) {
            System.err.println("Error returning to dashboard:");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleAddPhoto(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Photo");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );
        
        File selectedFile = fileChooser.showOpenDialog(SceneSwitcher.getPrimaryStage());
        if (selectedFile != null) {
            try {
                // Create photos directory if it doesn't exist
                File photosDir = new File("photos");
                if (!photosDir.exists()) {
                    photosDir.mkdirs();
                }
                
                // Copy file to photos directory
                String fileName = System.currentTimeMillis() + "_" + selectedFile.getName();
                File destFile = new File(photosDir, fileName);
                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                
                currentPhotoPath = destFile.getAbsolutePath();
                loadPhoto(currentPhotoPath);
                
            } catch (Exception e) {
                showStatus("Failed to add photo.", false);
                e.printStackTrace();
            }
        }
    }
    
    @FXML
    private void handleRemovePhoto(ActionEvent event) {
        photoImageView.setImage(null);
        currentPhotoPath = null;
        removePhotoButton.setVisible(false);
    }
    
    private void loadPhoto(String photoPath) {
        try {
            File photoFile = new File(photoPath);
            if (photoFile.exists()) {
                Image image = new Image(photoFile.toURI().toString());
                photoImageView.setImage(image);
                currentPhotoPath = photoPath;
                removePhotoButton.setVisible(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void createEntry(String title, String encryptedContent, String tags) throws Exception {
        Connection conn = DatabaseConfig.getConnection();
        String sql = "INSERT INTO entries (user_id, title, encrypted_content, photo_path, tags) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
        
        stmt.setInt(1, SceneSwitcher.getCurrentUser().getUserId());
        stmt.setString(2, title);
        stmt.setString(3, encryptedContent);
        stmt.setString(4, currentPhotoPath);
        stmt.setString(5, tags);
        
        stmt.executeUpdate();
    }
    
    private void showStatus(String message, boolean success) {
        statusLabel.setText(message);
        statusLabel.setStyle(success ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
        statusLabel.setVisible(true);
    }
}
