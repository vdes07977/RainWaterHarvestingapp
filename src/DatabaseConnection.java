import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/rainwaterharvesting";
    private static final String USER = "root";         // your MySQL username
    private static final String PASS = "root"; // your MySQL password

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found on classpath", e);
        }
        Connection con = DriverManager.getConnection(URL, USER, PASS);
        System.out.println("✅ Connected to MySQL Database!");
        return con;
    }
}
