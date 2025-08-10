package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import helper.DatabaseConfig;
import helper.DateUtil;
import helper.EncryptionUtil;
import helper.SceneSwitcher;
import model.Entry;

import javax.crypto.SecretKey;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SearchController {
    
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button backButton;
    @FXML private ListView<Entry> searchResultsListView;
    @FXML private Label resultsLabel;
    @FXML private CheckBox searchTitleCheckBox;
    @FXML private CheckBox searchContentCheckBox;
    @FXML private CheckBox searchTagsCheckBox;
    
    private ObservableList<Entry> searchResults;
    
    @FXML
    private void initialize() {
        System.out.println("Initializing Search scene...");
        searchResults = FXCollections.observableArrayList();
        searchResultsListView.setItems(searchResults);
        
        // Set default search options
        searchTitleCheckBox.setSelected(true);
        searchContentCheckBox.setSelected(true);
        searchTagsCheckBox.setSelected(true);
        
        // Set up list cell factory
        searchResultsListView.setCellFactory(listView -> new SearchResultCell());
        
        // Handle double-click to edit
        searchResultsListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Entry selectedEntry = searchResultsListView.getSelectionModel().getSelectedItem();
                if (selectedEntry != null) {
                    SceneSwitcher.switchToEditEntry(selectedEntry);
                }
            }
        });
        
        // Search on Enter key
        searchField.setOnAction(e -> handleSearch());
        
        resultsLabel.setText("Enter a search term to begin");
        
        // Verify user is logged in
        if (SceneSwitcher.getCurrentUser() == null) {
            System.err.println("Warning: No user logged in for Search!");
        } else {
            System.out.println("Search initialized for user: " + SceneSwitcher.getCurrentUser().getUsername());
        }
    }
    
    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        
        if (searchTerm.isEmpty()) {
            resultsLabel.setText("Please enter a search term.");
            return;
        }
        
        if (!searchTitleCheckBox.isSelected() && !searchContentCheckBox.isSelected() && !searchTagsCheckBox.isSelected()) {
            resultsLabel.setText("Please select at least one search option.");
            return;
        }
        
        try {
            searchResults.clear();
            
            Connection conn = DatabaseConfig.getConnection();
            String sql = "SELECT * FROM entries WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, SceneSwitcher.getCurrentUser().getUserId());
            
            ResultSet rs = stmt.executeQuery();
            
            SecretKey key = EncryptionUtil.getKeyFromPassword(SceneSwitcher.getCurrentUser().getUsername());
            
            while (rs.next()) {
                Entry entry = new Entry();
                entry.setEntryId(rs.getInt("entry_id"));
                entry.setUserId(rs.getInt("user_id"));
                entry.setTitle(rs.getString("title"));
                entry.setEncryptedContent(rs.getString("encrypted_content"));
                entry.setPhotoPath(rs.getString("photo_path"));
                entry.setTags(rs.getString("tags"));
                entry.setCreatedAt(rs.getTimestamp("created_at"));
                entry.setModifiedAt(rs.getTimestamp("modified_at"));
                
                // Check if entry matches search criteria
                boolean matches = false;
                
                if (searchTitleCheckBox.isSelected() && entry.getTitle() != null) {
                    if (entry.getTitle().toLowerCase().contains(searchTerm.toLowerCase())) {
                        matches = true;
                    }
                }
                
                if (searchTagsCheckBox.isSelected() && entry.getTags() != null) {
                    if (entry.getTags().toLowerCase().contains(searchTerm.toLowerCase())) {
                        matches = true;
                    }
                }
                
                if (searchContentCheckBox.isSelected() && entry.getEncryptedContent() != null) {
                    try {
                        String decryptedContent = EncryptionUtil.decrypt(entry.getEncryptedContent(), key);
                        if (decryptedContent.toLowerCase().contains(searchTerm.toLowerCase())) {
                            matches = true;
                        }
                    } catch (Exception e) {
                        // Skip this entry if decryption fails
                    }
                }
                
                if (matches) {
                    searchResults.add(entry);
                }
            }
            
            resultsLabel.setText("Found " + searchResults.size() + " result(s) for \"" + searchTerm + "\"");
            
        } catch (Exception e) {
            resultsLabel.setText("Search failed. Please try again.");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleBack(ActionEvent event) {
        System.out.println("Back button clicked in Search");
        try {
            SceneSwitcher.switchToDashboard();
        } catch (Exception e) {
            System.err.println("Error returning to dashboard:");
            e.printStackTrace();
        }
    }
    
    // Custom list cell for search results
    private class SearchResultCell extends ListCell<Entry> {
        @Override
        protected void updateItem(Entry entry, boolean empty) {
            super.updateItem(entry, empty);
            
            if (empty || entry == null) {
                setText(null);
                setGraphic(null);
            } else {
                VBox content = new VBox(5);
                
                Label titleLabel = new Label(entry.getTitle());
                titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                
                Label dateLabel = new Label("Modified: " + DateUtil.formatForDisplay(entry.getModifiedAt()));
                dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: gray;");
                
                content.getChildren().addAll(titleLabel, dateLabel);
                
                if (entry.getTags() != null && !entry.getTags().isEmpty()) {
                    Label tagsLabel = new Label("Tags: " + entry.getTags());
                    tagsLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: blue;");
                    content.getChildren().add(tagsLabel);
                }
                
                if (entry.getPhotoPath() != null && !entry.getPhotoPath().isEmpty()) {
                    Label photoLabel = new Label("📷 Has photo");
                    photoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: green;");
                    content.getChildren().add(photoLabel);
                }
                
                setGraphic(content);
            }
        }
    }
}
