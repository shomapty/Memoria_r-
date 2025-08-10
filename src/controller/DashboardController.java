package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import helper.DatabaseConfig;
import helper.DateUtil;
import helper.SceneSwitcher;
import model.Entry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardController {
    
    @FXML private Label welcomeLabel;
    @FXML private Label totalEntriesLabel;
    @FXML private Label recentEntriesLabel;
    @FXML private ListView<Entry> recentEntriesListView;
    @FXML private Button newEntryButton;
    @FXML private Button searchButton;
    @FXML private Button logoutButton;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private ListView<Entry> allEntriesListView;
    
    private ObservableList<Entry> entries;
    private ObservableList<Entry> recentEntries;
    
    @FXML
    private void initialize() {
        System.out.println("Initializing Dashboard...");
        
        // Check if user is set
        if (SceneSwitcher.getCurrentUser() != null) {
            welcomeLabel.setText("Welcome back, " + SceneSwitcher.getCurrentUser().getUsername() + "!");
            System.out.println("User found: " + SceneSwitcher.getCurrentUser().getUsername());
        } else {
            System.err.println("Warning: No current user found in Dashboard!");
            welcomeLabel.setText("Welcome to Memoria!");
        }
        
        entries = FXCollections.observableArrayList();
        recentEntries = FXCollections.observableArrayList();
        
        allEntriesListView.setItems(entries);
        recentEntriesListView.setItems(recentEntries);
        
        // Set up sort options
        sortComboBox.setItems(FXCollections.observableArrayList(
            "Most Recent", "Oldest First", "Title A-Z", "Title Z-A"
        ));
        sortComboBox.setValue("Most Recent");
        sortComboBox.setOnAction(e -> loadAllEntries());
        
        // Set up list cell factories
        allEntriesListView.setCellFactory(listView -> new EntryListCell());
        recentEntriesListView.setCellFactory(listView -> new EntryListCell());
        
        // Handle double-click to edit
        allEntriesListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Entry selectedEntry = allEntriesListView.getSelectionModel().getSelectedItem();
                if (selectedEntry != null) {
                    SceneSwitcher.switchToEditEntry(selectedEntry);
                }
            }
        });
        
        recentEntriesListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Entry selectedEntry = recentEntriesListView.getSelectionModel().getSelectedItem();
                if (selectedEntry != null) {
                    SceneSwitcher.switchToEditEntry(selectedEntry);
                }
            }
        });
        
        // Load data
        loadDashboardData();
        System.out.println("Dashboard initialization complete");
    }
    
    @FXML
    private void handleNewEntry(ActionEvent event) {
        System.out.println("New Entry button clicked");
        try {
            SceneSwitcher.switchToNewEntry();
        } catch (Exception e) {
            System.err.println("Error switching to New Entry:");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSearch(ActionEvent event) {
        System.out.println("Search button clicked");
        try {
            SceneSwitcher.switchToSearch();
        } catch (Exception e) {
            System.err.println("Error switching to Search:");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleLogout(ActionEvent event) {
        System.out.println("Logout button clicked");
        try {
            SceneSwitcher.setCurrentUser(null);
            SceneSwitcher.switchToLogin();
        } catch (Exception e) {
            System.err.println("Error during logout:");
            e.printStackTrace();
        }
    }
    
    private void loadDashboardData() {
        loadRecentEntries();
        loadAllEntries();
        updateStatistics();
    }
    
    private void loadRecentEntries() {
        try {
            recentEntries.clear();
            
            Connection conn = DatabaseConfig.getConnection();
            String sql = "SELECT * FROM entries WHERE user_id = ? ORDER BY modified_at DESC LIMIT 5";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, SceneSwitcher.getCurrentUser().getUserId());
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Entry entry = createEntryFromResultSet(rs);
                recentEntries.add(entry);
            }
            
            recentEntriesLabel.setText("Recent Entries (" + recentEntries.size() + ")");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadAllEntries() {
        try {
            entries.clear();
            
            Connection conn = DatabaseConfig.getConnection();
            String sql = "SELECT * FROM entries WHERE user_id = ? ORDER BY " + getSortClause();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, SceneSwitcher.getCurrentUser().getUserId());
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Entry entry = createEntryFromResultSet(rs);
                entries.add(entry);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private Entry createEntryFromResultSet(ResultSet rs) throws Exception {
        Entry entry = new Entry();
        entry.setEntryId(rs.getInt("entry_id"));
        entry.setUserId(rs.getInt("user_id"));
        entry.setTitle(rs.getString("title"));
        entry.setEncryptedContent(rs.getString("encrypted_content"));
        entry.setPhotoPath(rs.getString("photo_path"));
        entry.setTags(rs.getString("tags"));
        entry.setCreatedAt(rs.getTimestamp("created_at"));
        entry.setModifiedAt(rs.getTimestamp("modified_at"));
        return entry;
    }
    
    private void updateStatistics() {
        totalEntriesLabel.setText("Total Entries: " + entries.size());
    }
    
    private String getSortClause() {
        String sortOption = sortComboBox.getValue();
        switch (sortOption) {
            case "Oldest First":
                return "created_at ASC";
            case "Title A-Z":
                return "title ASC";
            case "Title Z-A":
                return "title DESC";
            default: // Most Recent
                return "modified_at DESC";
        }
    }
    
    // Custom list cell for entries
    private class EntryListCell extends ListCell<Entry> {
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
