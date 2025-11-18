import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.SQLException;

public class RainwaterAppFX extends Application {
    private Connection connection;
    private MainMenuFX mainMenu;

    @Override
    public void start(Stage primaryStage) {
        try {
            // Establish database connection
            connection = DatabaseConnection.getConnection();

            if (connection != null) {
                mainMenu = new MainMenuFX(connection);
                Scene scene = mainMenu.createScene();

                primaryStage.setTitle("🌧 Rainwater Harvesting Management System");
                primaryStage.setScene(scene);
                primaryStage.setWidth(800);
                primaryStage.setHeight(600);
                primaryStage.show();
            } else {
                showErrorDialog("Connection Failed", "Failed to establish database connection!");
            }
        } catch (SQLException e) {
            showErrorDialog("Database Error", "Database Error: " + e.getMessage());
        }
    }

    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() throws Exception {
        if (connection != null && !connection.isClosed()) {
            connection.close();
            System.out.println("Connection closed.");
        }
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
