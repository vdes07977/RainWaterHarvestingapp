import java.sql.*;
import java.util.Scanner;

public class MainMenu {
    private final Connection con;
    private final Scanner sc = new Scanner(System.in);

    public MainMenu(Connection con) {
        this.con = con;
    }

    public void show() {
        int choice;
        do {
            System.out.println("\n=== 🌧 RAINWATER HARVESTING LOG ===");
            System.out.println("1. View Tanks");
            System.out.println("2. Add New Tank");
            System.out.println("3. View Rain Events");
            System.out.println("4. View Usage Logs");
            System.out.println("5. View Maintenance Records");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> viewTanks();
                case 2 -> addTank();
                case 3 -> viewRainEvents();
                case 4 -> viewUsageLogs();
                case 5 -> viewMaintenance();
                case 6 -> System.out.println("👋 Exiting...");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 6);
    }

    private void viewTanks() {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM RainwaterTank")) {
            System.out.println("\n-- Tanks --");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %dL\n",
                        rs.getInt("Tank_ID"),
                        rs.getString("Location"),
                        rs.getString("Type"),
                        rs.getInt("Capacity"));
            }
        } catch (SQLException e) {
            System.out.println("Error viewing tanks: " + e.getMessage());
        }
    }

    private void addTank() {
        try {
            System.out.print("Enter Capacity (L): ");
            int capacity = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter Location: ");
            String location = sc.nextLine();
            System.out.print("Enter Type: ");
            String type = sc.nextLine();

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO RainwaterTank (Capacity, Location, Type) VALUES (?, ?, ?)")) {
                ps.setInt(1, capacity);
                ps.setString(2, location);
                ps.setString(3, type);
                ps.executeUpdate();
                System.out.println("✅ New tank added!");
            }
        } catch (SQLException e) {
            System.out.println("Error adding tank: " + e.getMessage());
        }
    }

    private void viewRainEvents() {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM RainEvent")) {
            System.out.println("\n-- Rain Events --");
            while (rs.next()) {
                System.out.printf("%d | %s | %.2f mm | %d L Collected\n",
                        rs.getInt("Event_ID"),
                        rs.getDate("Date"),
                        rs.getDouble("RainfallAmount"),
                        rs.getInt("CollectedWater"));
            }
        } catch (SQLException e) {
            System.out.println("Error viewing rain events: " + e.getMessage());
        }
    }

    private void viewUsageLogs() {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM UsageLog")) {
            System.out.println("\n-- Usage Logs --");
            while (rs.next()) {
                System.out.printf("%d | Tank %d | %s | %d L | %s\n",
                        rs.getInt("Usage_ID"),
                        rs.getInt("Tank_ID"),
                        rs.getDate("Date"),
                        rs.getInt("AmountUsed"),
                        rs.getString("Purpose"));
            }
        } catch (SQLException e) {
            System.out.println("Error viewing usage logs: " + e.getMessage());
        }
    }

    private void viewMaintenance() {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Maintenance")) {
            System.out.println("\n-- Maintenance Records --");
            while (rs.next()) {
                System.out.printf("%d | Tank %d | %s | %s | ₹%.2f\n",
                        rs.getInt("Maintenance_ID"),
                        rs.getInt("Tank_ID"),
                        rs.getDate("Date"),
                        rs.getString("Description"),
                        rs.getDouble("Cost"));
            }
        } catch (SQLException e) {
            System.out.println("Error viewing maintenance: " + e.getMessage());
        }
    }
}
