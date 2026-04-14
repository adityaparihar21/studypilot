package com.aismartstudyplanner;

import com.aismartstudyplanner.controller.LoginController;
import com.aismartstudyplanner.model.StudentUser;
import com.aismartstudyplanner.service.UserService;
import com.aismartstudyplanner.utils.SessionContext;
import com.aismartstudyplanner.utils.UserPreferences;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        try {
            DatabaseManager.init();
        } catch (RuntimeException e) {
            showDatabaseError(e);
            return;
        }

        // Check for saved user ID and auto-login if found
        int savedUserId = UserPreferences.getSavedUserId();
        if (savedUserId != -1) {
            UserService userService = new UserService();
            StudentUser savedUser = userService.getUserById(savedUserId);
            if (savedUser != null) {
                SessionContext.setCurrentUser(savedUser);
                navigateToDashboard(stage);
                return;
            }
        }

        // Show login screen if no saved user or saved user not found
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/fxml/login.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/ui/css/style.css").toExternalForm());

        stage.setTitle("StudyPilot");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private void navigateToDashboard(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/fxml/dashboard.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/ui/css/style.css").toExternalForm());

        stage.setTitle("StudyPilot - Dashboard");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private void showDatabaseError(Exception exception) {
        String details = exception.getMessage();
        if (exception.getCause() != null) {
            details += "\nCause: " + exception.getCause().getMessage();
        }

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Database Connection Error");
        alert.setHeaderText("Unable to connect to the database.");
        alert.setContentText("Please verify your MySQL server is running, the database exists, and DB_URL/DB_USER/DB_PASSWORD are correct.\n\n" + details);
        alert.showAndWait();
        Platform.exit();
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        DatabaseManager.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
