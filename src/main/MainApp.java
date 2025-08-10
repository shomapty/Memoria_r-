package main;

import javafx.application.Application;
import javafx.stage.Stage;
import helper.DatabaseConfig;
import helper.SceneSwitcher;

public class MainApp extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialize database connection
            DatabaseConfig.initializeDatabase();
            
            // Set up the primary stage
            primaryStage.setTitle("Memoria - Personal Memory Journal");
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            
            // Initialize scene switcher with primary stage
            SceneSwitcher.initialize(primaryStage);
            
            // Show login scene first
            SceneSwitcher.switchToLogin();
            
            primaryStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void stop() {
        // Clean up database connections
        DatabaseConfig.closeConnection();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
