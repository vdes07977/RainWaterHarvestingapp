import java.sql.Connection;
import java.sql.SQLException;

public class RainwaterApp {
    public static void main(String[] args) {
        try (Connection con = DatabaseConnection.getConnection()) {
            if (con != null) {
                MainMenu menu = new MainMenu(con); // ✅ pass connection in constructor
                menu.show(); // ✅ call show() with no argument
            } else {
                System.out.println("❌ Failed to establish connection!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Database Error: " + e.getMessage());
        }
    }
}
