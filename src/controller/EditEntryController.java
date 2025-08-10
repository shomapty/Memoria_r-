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

public class EditEntryController {
    
    @FXML private TextField titleField;
    @FXML private HTMLEditor contentEditor;
    @FXML private TextField tagsField;
    @FXML private ImageView photoImageView;
    @FXML private Button saveButton;
    @FXML private Button deleteButton;
    @FXML private Button cancelButton;
    @FXML private Button addPhotoButton;
    @FXML private Button removePhotoButton;
    @FXML private Label statusLabel;
    
    private Entry currentEntry;
    private String currentPhotoPath;
    
    @FXML
    private void initialize() {
        System.out.println("Initializing Edit Entry scene...");
        statusLabel.setVisible(false);
        removePhotoButton.setVisible(false);
        
        // Verify user is logged in
        if (SceneSwitcher.getCurrentUser() == null) {
            System.err.println("Warning: No user logged in for Edit Entry!");
            return;
        }
        
        // Load the current entry
        currentEntry = SceneSwitcher.getCurrentEntry();
        if (currentEntry != null) {
            System.out.println("Loading entry: " + currentEntry.getTitle());
            loadEntry(currentEntry);
        } else {
            System.err.println("Warning: No entry to edit!");
        }
    }
    
    private void loadEntry(Entry entry) {
        titleField.setText(entry.getTitle());
        tagsField.setText(entry.getTags());
        
        // Decrypt content
        try {
            SecretKey key = EncryptionUtil.getKeyFromPassword(SceneSwitcher.getCurrentUser().getUsername());
            String decryptedContent = EncryptionUtil.decrypt(entry.getEncryptedContent(), key);
            contentEditor.setHtmlText(decryptedContent);
        } catch (Exception e) {
            contentEditor.setHtmlText("Error decrypting content");
            e.printStackTrace();
        }
        
        // Load photo if exists
        if (entry.getPhotoPath() != null && !entry.getPhotoPath().isEmpty()) {
            loadPhoto(entry.getPhotoPath());
        }
    }
    
    @FXML
    private void handleSave(ActionEvent event) {
        String title = titleField.getText().trim();
        String content = contentEditor.getHtmlText();
        String tags = tagsField.getText().trim();
        
        if (title.isEmpty()) {
            showStatus("Please enter a title.", false);
            return;
        }
        
        try {
            // Encrypt content
            SecretKey key = EncryptionUtil.getKeyFromPassword(SceneSwitcher.getCurrentUser().getUsername());
            String encryptedContent = EncryptionUtil.encrypt(content, key);
            
            updateEntry(title, encryptedContent, tags);
            showStatus("Entry updated successfully!", true);
            
            // Wait a moment then go back to dashboard
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    javafx.application.Platform.runLater(() -> SceneSwitcher.switchToDashboard());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
            
        } catch (Exception e) {
            showStatus("Failed to update entry.", false);
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleDelete(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Entry");
        alert.setHeaderText("Are you sure you want to delete this entry?");
        alert.setContentText("This action cannot be undone.");
        
        if (alert.showAndWait().get() == ButtonType.OK) {
            try {
                deleteEntry();
                SceneSwitcher.switchToDashboard();
            } catch (Exception e) {
                showStatus("Failed to delete entry.", false);
                e.printStackTrace();
            }
        }
    }
    
    @FXML
    private void handleCancel(ActionEvent event) {
        System.out.println("Cancel button clicked in Edit Entry");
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
    
    private void updateEntry(String title, String encryptedContent, String tags) throws Exception {
        Connection conn = DatabaseConfig.getConnection();
        String sql = "UPDATE entries SET title = ?, encrypted_content = ?, photo_path = ?, tags = ?, modified_at = CURRENT_TIMESTAMP WHERE entry_id = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        
        stmt.setString(1, title);
        stmt.setString(2, encryptedContent);
        stmt.setString(3, currentPhotoPath);
        stmt.setString(4, tags);
        stmt.setInt(5, currentEntry.getEntryId());
        
        stmt.executeUpdate();
        
        // Update current entry object
        currentEntry.setTitle(title);
        currentEntry.setEncryptedContent(encryptedContent);
        currentEntry.setPhotoPath(currentPhotoPath);
        currentEntry.setTags(tags);
    }
    
    private void deleteEntry() throws Exception {
        Connection conn = DatabaseConfig.getConnection();
        String sql = "DELETE FROM entries WHERE entry_id = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, currentEntry.getEntryId());
        stmt.executeUpdate();
        
        // Delete photo file if exists
        if (currentEntry.getPhotoPath() != null) {
            File photoFile = new File(currentEntry.getPhotoPath());
            if (photoFile.exists()) {
                photoFile.delete();
            }
        }
    }
    
    private void showStatus(String message, boolean success) {
        statusLabel.setText(message);
        statusLabel.setStyle(success ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
        statusLabel.setVisible(true);
    }
}
