package helper;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.User;
import model.Entry;

public class SceneSwitcher {
    private static Stage primaryStage;
    private static User currentUser;
    private static Entry currentEntry;
    
    public static void initialize(Stage stage) {
        primaryStage = stage;
    }
    
    public static void switchToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(SceneSwitcher.class.getResource("/scene/LoginScene.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 400, 500);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Memoria - Login");
            primaryStage.centerOnScreen();
        } catch (Exception e) {
            System.err.println("Error switching to Login scene:");
            e.printStackTrace();
        }
    }
    
    public static void switchToSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(SceneSwitcher.class.getResource("/scene/SignUpScene.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 400, 600);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Memoria - Sign Up");
            primaryStage.centerOnScreen();
        } catch (Exception e) {
            System.err.println("Error switching to SignUp scene:");
            e.printStackTrace();
        }
    }
    
    public static void switchToDashboard() {
        try {
            System.out.println("Switching to Dashboard scene...");
            FXMLLoader loader = new FXMLLoader(SceneSwitcher.class.getResource("/scene/DashboardScene.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1200, 800);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Memoria - Dashboard");
            primaryStage.centerOnScreen();
            System.out.println("Successfully switched to Dashboard scene");
        } catch (Exception e) {
            System.err.println("Error switching to Dashboard scene:");
            e.printStackTrace();
        }
    }
    
    public static void switchToNewEntry() {
        try {
            System.out.println("Switching to New Entry scene...");
            currentEntry = null; // Clear current entry for new entry
            FXMLLoader loader = new FXMLLoader(SceneSwitcher.class.getResource("/scene/NewEntryScene.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 900, 700);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Memoria - New Entry");
            primaryStage.centerOnScreen();
            System.out.println("Successfully switched to New Entry scene");
        } catch (Exception e) {
            System.err.println("Error switching to New Entry scene:");
            e.printStackTrace();
        }
    }
    
    public static void switchToEditEntry(Entry entry) {
        try {
            System.out.println("Switching to Edit Entry scene...");
            currentEntry = entry;
            FXMLLoader loader = new FXMLLoader(SceneSwitcher.class.getResource("/scene/EditEntryScene.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 900, 700);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Memoria - Edit Entry");
            primaryStage.centerOnScreen();
            System.out.println("Successfully switched to Edit Entry scene");
        } catch (Exception e) {
            System.err.println("Error switching to Edit Entry scene:");
            e.printStackTrace();
        }
    }
    
    public static void switchToSearch() {
        try {
            System.out.println("Switching to Search scene...");
            FXMLLoader loader = new FXMLLoader(SceneSwitcher.class.getResource("/scene/SearchScene.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1000, 700);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Memoria - Search");
            primaryStage.centerOnScreen();
            System.out.println("Successfully switched to Search scene");
        } catch (Exception e) {
            System.err.println("Error switching to Search scene:");
            e.printStackTrace();
        }
    }
    
    public static User getCurrentUser() {
        return currentUser;
    }
    
    public static void setCurrentUser(User user) {
        currentUser = user;
        if (user != null) {
            System.out.println("Current user set: " + user.getUsername());
        } else {
            System.out.println("Current user cleared");
        }
    }
    
    public static Entry getCurrentEntry() {
        return currentEntry;
    }
    
    public static void setCurrentEntry(Entry entry) {
        currentEntry = entry;
    }
    
    public static Stage getPrimaryStage() {
        return primaryStage;
    }
}
