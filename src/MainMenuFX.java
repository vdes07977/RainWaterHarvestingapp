import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.sql.*;
import java.time.LocalDate;

public class MainMenuFX {
    private final Connection connection;
    private BorderPane root;
    private VBox centerContent;

    public MainMenuFX(Connection connection) {
        this.connection = connection;
    }

    public Scene createScene() {
        root = new BorderPane();
        root.setStyle("-fx-font-family: 'Segoe UI', Arial; -fx-font-size: 12px; -fx-base: #ecf0f1;");

        // Create top menu bar
        MenuBar menuBar = createMenuBar();
        root.setTop(menuBar);

        // Create center content area
        centerContent = new VBox(15);
        centerContent.setPadding(new Insets(20));
        centerContent.setStyle("-fx-background-color: #ffffff;");

        // Create button panel
        VBox buttonPanel = createButtonPanel();
        root.setLeft(buttonPanel);

        // Show home screen initially
        showHome();
        root.setCenter(centerContent);

        return new Scene(root, 1000, 700);
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        
        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> System.exit(0));
        fileMenu.getItems().add(exitItem);
        
        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> showAbout());
        helpMenu.getItems().add(aboutItem);
        
        menuBar.getMenus().addAll(fileMenu, helpMenu);
        return menuBar;
    }

    private VBox createButtonPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 0 1 0 0; -fx-background-color: #34495e;");
        panel.setPrefWidth(180);

        Label label = new Label("☰ Navigation");
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");

        Button homeBtn = createButton("🏠 Home", e -> showHome());
        Button viewTanksBtn = createButton("💧 View Tanks", e -> showViewTanks());
        Button addTankBtn = createButton("➕ Add Tank", e -> showAddTank());
        Button rainEventsBtn = createButton("🌧️ Rain Events", e -> showRainEvents());
        Button usageLogsBtn = createButton("💦 Usage Logs", e -> showUsageLogs());
        Button maintenanceBtn = createButton("🔧 Maintenance", e -> showMaintenance());

        panel.getChildren().addAll(label, new Separator(), homeBtn, viewTanksBtn, addTankBtn, 
                                   rainEventsBtn, usageLogsBtn, maintenanceBtn);

        return panel;
    }

    private Button createButton(String text, javafx.event.EventHandler<javafx.event.ActionEvent> handler) {
        Button button = new Button(text);
        button.setPrefWidth(150);
        button.setStyle("-fx-font-size: 11px; -fx-padding: 10px; -fx-background-color: #3498db; -fx-text-fill: white; -fx-border-radius: 4; -fx-font-weight: bold;");
        button.setOnMouseEntered(e -> button.setStyle("-fx-font-size: 11px; -fx-padding: 10px; -fx-background-color: #2980b9; -fx-text-fill: white; -fx-border-radius: 4; -fx-font-weight: bold;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-font-size: 11px; -fx-padding: 10px; -fx-background-color: #3498db; -fx-text-fill: white; -fx-border-radius: 4; -fx-font-weight: bold;"));
        button.setOnAction(handler);
        return button;
    }

    // Home Screen
    private void showHome() {
        centerContent.getChildren().clear();
        
        Label title = new Label("🌧 Rainwater Harvesting Management System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label subtitle = new Label("Welcome to the Rainwater Harvesting Log");
        subtitle.setStyle("-fx-font-size: 14px;");

        TextArea infoArea = new TextArea();
        infoArea.setEditable(false);
        infoArea.setWrapText(true);
        infoArea.setText(
            "🌍 RAINWATER HARVESTING SYSTEM\n\n" +
            "This application helps you manage:\n\n" +
            "• Water Tanks - Track your rainwater storage tanks\n" +
            "• Rain Events - Log rainfall data and collection amounts\n" +
            "• Usage Logs - Monitor water consumption\n" +
            "• Maintenance Records - Keep track of maintenance activities\n\n" +
            "Use the menu on the left to navigate through different features."
        );

        centerContent.getChildren().addAll(title, subtitle, new Separator(), infoArea);
    }

    // View Tanks
    private void showViewTanks() {
        centerContent.getChildren().clear();

        Label title = new Label("💧 Water Tanks");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        ScrollPane scrollPane = new ScrollPane();
        FlowPane tankGrid = new FlowPane(15, 15);
        tankGrid.setPadding(new Insets(10));
        tankGrid.setPrefWrapLength(900);
        tankGrid.setStyle("-fx-background-color: white;");

        try {
            loadTanksVisual(tankGrid);
        } catch (SQLException e) {
            showError("Error loading tanks: " + e.getMessage());
        }

        scrollPane.setContent(tankGrid);
        scrollPane.setFitToWidth(true);
        centerContent.getChildren().addAll(title, scrollPane);
    }

    private void loadTanksVisual(FlowPane tankGrid) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT t.Tank_ID, t.Capacity, t.Location, t.Type, COALESCE(SUM(u.AmountUsed), 0) as TotalUsed " +
                "FROM RainwaterTank t " +
                "LEFT JOIN UsageLog u ON t.Tank_ID = u.Tank_ID " +
                "GROUP BY t.Tank_ID, t.Capacity, t.Location, t.Type")) {
            while (rs.next()) {
                int tankId = rs.getInt("Tank_ID");
                int capacity = rs.getInt("Capacity");
                String location = rs.getString("Location");
                String type = rs.getString("Type");
                int usedWater = rs.getInt("TotalUsed");
                
                TankVisualizer tank = new TankVisualizer(tankId, location, type, capacity, usedWater);
                tankGrid.getChildren().add(tank);
            }
        }
    }

    private void loadTanks(TableView<Tank> table) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM RainwaterTank")) {
            while (rs.next()) {
                Tank tank = new Tank(
                    rs.getInt("Tank_ID"),
                    rs.getInt("Capacity"),
                    rs.getString("Location"),
                    rs.getString("Type")
                );
                table.getItems().add(tank);
            }
        }
    }

    // Add Tank
    private void showAddTank() {
        centerContent.getChildren().clear();

        Label title = new Label("Add New Tank");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(15));

        TextField capacityField = new TextField();
        capacityField.setPromptText("Enter capacity in liters");

        TextField locationField = new TextField();
        locationField.setPromptText("Enter location");

        TextField typeField = new TextField();
        typeField.setPromptText("Enter tank type");

        form.add(new Label("Capacity (L):"), 0, 0);
        form.add(capacityField, 1, 0);
        form.add(new Label("Location:"), 0, 1);
        form.add(locationField, 1, 1);
        form.add(new Label("Type:"), 0, 2);
        form.add(typeField, 1, 2);

        Button addButton = new Button("Add Tank");
        addButton.setStyle("-fx-font-size: 12px; -fx-padding: 8px;");
        addButton.setOnAction(e -> {
            try {
                addTankToDatabase(
                    Integer.parseInt(capacityField.getText()),
                    locationField.getText(),
                    typeField.getText()
                );
                showSuccess("Tank added successfully!");
                capacityField.clear();
                locationField.clear();
                typeField.clear();
            } catch (NumberFormatException ex) {
                showError("Please enter a valid capacity number!");
            } catch (SQLException ex) {
                showError("Error adding tank: " + ex.getMessage());
            }
        });

        centerContent.getChildren().addAll(title, form, addButton);
    }

    private void addTankToDatabase(int capacity, String location, String type) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO RainwaterTank (Capacity, Location, Type) VALUES (?, ?, ?)")) {
            ps.setInt(1, capacity);
            ps.setString(2, location);
            ps.setString(3, type);
            ps.executeUpdate();
        }
    }

    // View Rain Events
    private void showRainEvents() {
        centerContent.getChildren().clear();

        Label title = new Label("🌧️ Rain Events");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox controlBox = new HBox(10);
        controlBox.setStyle("-fx-padding: 10; -fx-background-color: #ecf0f1; -fx-border-radius: 4;");
        Button addBtn = new Button("+ Add New Rain Event");
        addBtn.setStyle("-fx-font-size: 12px; -fx-padding: 8px 15px; -fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        addBtn.setOnAction(e -> showAddRainEvent());
        controlBox.getChildren().add(addBtn);

        TableView<RainEventFX> table = new TableView<>();

        TableColumn<RainEventFX, Integer> idCol = new TableColumn<>("Event ID");
        idCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getEventId()).asObject());

        TableColumn<RainEventFX, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDate()));

        TableColumn<RainEventFX, Double> rainfallCol = new TableColumn<>("Rainfall (mm)");
        rainfallCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getRainfallAmount()).asObject());

        TableColumn<RainEventFX, Integer> collectedCol = new TableColumn<>("Collected (L)");
        collectedCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getCollectedWater()).asObject());

        table.getColumns().addAll(idCol, dateCol, rainfallCol, collectedCol);

        try {
            loadRainEvents(table);
        } catch (SQLException e) {
            showError("Error loading rain events: " + e.getMessage());
        }

        centerContent.getChildren().addAll(title, controlBox, table);
    }

    private void showAddRainEvent() {
        centerContent.getChildren().clear();

        Label title = new Label("➕ Add New Rain Event");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-border-color: #ddd; -fx-border-radius: 4; -fx-padding: 20;");

        // Date picker
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(java.time.LocalDate.now());

        // Rainfall amount
        TextField rainfallField = new TextField();
        rainfallField.setPromptText("Enter rainfall amount in mm");

        // Collected water
        TextField collectedField = new TextField();
        collectedField.setPromptText("Enter collected water in liters");

        form.add(new Label("Date:"), 0, 0);
        form.add(datePicker, 1, 0);
        form.add(new Label("Rainfall (mm):"), 0, 1);
        form.add(rainfallField, 1, 1);
        form.add(new Label("Collected Water (L):"), 0, 2);
        form.add(collectedField, 1, 2);

        HBox buttonBox = new HBox(10);
        Button saveBtn = new Button("💾 Save Rain Event");
        saveBtn.setStyle("-fx-font-size: 12px; -fx-padding: 8px 15px; -fx-background-color: #3498db; -fx-text-fill: white;");
        Button backBtn = new Button("⬅ Back");
        backBtn.setStyle("-fx-font-size: 12px; -fx-padding: 8px 15px; -fx-background-color: #95a5a6; -fx-text-fill: white;");

        saveBtn.setOnAction(e -> {
            try {
                String date = datePicker.getValue().toString();
                double rainfall = Double.parseDouble(rainfallField.getText());
                int collected = Integer.parseInt(collectedField.getText());

                if (rainfall < 0 || collected < 0) {
                    showError("Values cannot be negative!");
                    return;
                }

                addRainEventToDatabase(date, rainfall, collected);
                showSuccess("Rain event added successfully!");
                showRainEvents();
            } catch (NumberFormatException ex) {
                showError("Please enter valid numbers for rainfall and collected water!");
            } catch (SQLException ex) {
                showError("Error adding rain event: " + ex.getMessage());
            }
        });

        backBtn.setOnAction(e -> showRainEvents());

        buttonBox.getChildren().addAll(saveBtn, backBtn);

        centerContent.getChildren().addAll(title, form, buttonBox);
    }

    private void addRainEventToDatabase(String date, double rainfall, int collected) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO RainEvent (Date, RainfallAmount, CollectedWater) VALUES (?, ?, ?)")) {
            ps.setString(1, date);
            ps.setDouble(2, rainfall);
            ps.setInt(3, collected);
            ps.executeUpdate();
        }
    }

    private void loadRainEvents(TableView<RainEventFX> table) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM RainEvent")) {
            while (rs.next()) {
                RainEventFX event = new RainEventFX(
                    rs.getInt("Event_ID"),
                    rs.getDate("Date").toString(),
                    rs.getDouble("RainfallAmount"),
                    rs.getInt("CollectedWater")
                );
                table.getItems().add(event);
            }
        }
    }

    // View Usage Logs
    private void showUsageLogs() {
        centerContent.getChildren().clear();

        Label title = new Label("💦 Usage Logs");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox controlBox = new HBox(10);
        controlBox.setStyle("-fx-padding: 10; -fx-background-color: #ecf0f1; -fx-border-radius: 4;");
        Button addBtn = new Button("+ Add New Usage Log");
        addBtn.setStyle("-fx-font-size: 12px; -fx-padding: 8px 15px; -fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        addBtn.setOnAction(e -> showAddUsageLog());
        controlBox.getChildren().add(addBtn);

        TableView<UsageLogFX> table = new TableView<>();

        TableColumn<UsageLogFX, Integer> idCol = new TableColumn<>("Usage ID");
        idCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getUsageId()).asObject());

        TableColumn<UsageLogFX, Integer> tankCol = new TableColumn<>("Tank ID");
        tankCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getTankId()).asObject());

        TableColumn<UsageLogFX, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDate()));

        TableColumn<UsageLogFX, Integer> quantityCol = new TableColumn<>("Amount Used (L)");
        quantityCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getQuantity()).asObject());

        table.getColumns().addAll(idCol, tankCol, dateCol, quantityCol);

        try {
            loadUsageLogs(table);
        } catch (SQLException e) {
            showError("Error loading usage logs: " + e.getMessage());
        }

        centerContent.getChildren().addAll(title, controlBox, table);
    }

    private void showAddUsageLog() {
        centerContent.getChildren().clear();

        Label title = new Label("➕ Add New Usage Log");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-border-color: #ddd; -fx-border-radius: 4; -fx-padding: 20;");

        // Tank selection
        ComboBox<Integer> tankCombo = new ComboBox<>();
        try {
            loadAvailableTanks(tankCombo);
        } catch (SQLException e) {
            showError("Error loading tanks: " + e.getMessage());
        }

        // Date picker
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(java.time.LocalDate.now());

        // Amount used
        TextField amountField = new TextField();
        amountField.setPromptText("Enter amount used in liters");

        form.add(new Label("Select Tank:"), 0, 0);
        form.add(tankCombo, 1, 0);
        form.add(new Label("Date:"), 0, 1);
        form.add(datePicker, 1, 1);
        form.add(new Label("Amount Used (L):"), 0, 2);
        form.add(amountField, 1, 2);

        HBox buttonBox = new HBox(10);
        Button saveBtn = new Button("💾 Save Usage Log");
        saveBtn.setStyle("-fx-font-size: 12px; -fx-padding: 8px 15px; -fx-background-color: #27ae60; -fx-text-fill: white;");
        Button backBtn = new Button("⬅ Back");
        backBtn.setStyle("-fx-font-size: 12px; -fx-padding: 8px 15px; -fx-background-color: #95a5a6; -fx-text-fill: white;");

        saveBtn.setOnAction(e -> {
            try {
                if (tankCombo.getValue() == null) {
                    showError("Please select a tank!");
                    return;
                }
                int tankId = tankCombo.getValue();
                String date = datePicker.getValue().toString();
                int amount = Integer.parseInt(amountField.getText());

                addUsageLogToDatabase(tankId, date, amount);
                showSuccess("Usage log added successfully!");
                showUsageLogs();
            } catch (NumberFormatException ex) {
                showError("Please enter a valid amount!");
            } catch (SQLException ex) {
                showError("Error adding usage log: " + ex.getMessage());
            }
        });

        backBtn.setOnAction(e -> showUsageLogs());

        buttonBox.getChildren().addAll(saveBtn, backBtn);

        centerContent.getChildren().addAll(title, form, buttonBox);
    }

    private void loadAvailableTanks(ComboBox<Integer> comboBox) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT Tank_ID FROM RainwaterTank")) {
            while (rs.next()) {
                comboBox.getItems().add(rs.getInt("Tank_ID"));
            }
        }
    }

    private void addUsageLogToDatabase(int tankId, String date, int amount) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO UsageLog (Tank_ID, Date, AmountUsed, Purpose) VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, tankId);
            ps.setString(2, date);
            ps.setInt(3, amount);
            ps.setString(4, "Added via UI");
            ps.executeUpdate();
        }
    }

    private void loadUsageLogs(TableView<UsageLogFX> table) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM UsageLog")) {
            while (rs.next()) {
                UsageLogFX log = new UsageLogFX(
                    rs.getInt("Usage_ID"),
                    rs.getInt("Tank_ID"),
                    rs.getDate("Date").toString(),
                    rs.getInt("AmountUsed")
                );
                table.getItems().add(log);
            }
        }
    }

    // View Maintenance Records
    private void showMaintenance() {
        centerContent.getChildren().clear();

        Label title = new Label("🔧 Maintenance Records");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox controlBox = new HBox(10);
        controlBox.setStyle("-fx-padding: 10; -fx-background-color: #ecf0f1; -fx-border-radius: 4;");
        Button addBtn = new Button("+ Add New Maintenance");
        addBtn.setStyle("-fx-font-size: 12px; -fx-padding: 8px 15px; -fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        addBtn.setOnAction(e -> showAddMaintenance());
        controlBox.getChildren().add(addBtn);

        TableView<MaintenanceFX> table = new TableView<>();

        TableColumn<MaintenanceFX, Integer> idCol = new TableColumn<>("Maintenance ID");
        idCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getMaintenanceId()).asObject());

        TableColumn<MaintenanceFX, Integer> tankCol = new TableColumn<>("Tank ID");
        tankCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getTankId()).asObject());

        TableColumn<MaintenanceFX, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDate()));

        TableColumn<MaintenanceFX, String> typeCol = new TableColumn<>("Description");
        typeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getType()));

        table.getColumns().addAll(idCol, tankCol, dateCol, typeCol);

        try {
            loadMaintenance(table);
        } catch (SQLException e) {
            showError("Error loading maintenance records: " + e.getMessage());
        }

        centerContent.getChildren().addAll(title, controlBox, table);
    }

    private void showAddMaintenance() {
        centerContent.getChildren().clear();

        Label title = new Label("➕ Add New Maintenance Record");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-border-color: #ddd; -fx-border-radius: 4; -fx-padding: 20;");

        // Tank selection
        ComboBox<Integer> tankCombo = new ComboBox<>();
        try {
            loadAvailableTanks(tankCombo);
        } catch (SQLException e) {
            showError("Error loading tanks: " + e.getMessage());
        }

        // Date picker
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(java.time.LocalDate.now());

        // Description
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Enter maintenance description (e.g., Tank Cleaning, Pipe Repair)");
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefHeight(80);

        form.add(new Label("Select Tank:"), 0, 0);
        form.add(tankCombo, 1, 0);
        form.add(new Label("Date:"), 0, 1);
        form.add(datePicker, 1, 1);
        form.add(new Label("Description:"), 0, 2);
        form.add(descriptionArea, 1, 2);

        HBox buttonBox = new HBox(10);
        Button saveBtn = new Button("💾 Save Maintenance");
        saveBtn.setStyle("-fx-font-size: 12px; -fx-padding: 8px 15px; -fx-background-color: #e74c3c; -fx-text-fill: white;");
        Button backBtn = new Button("⬅ Back");
        backBtn.setStyle("-fx-font-size: 12px; -fx-padding: 8px 15px; -fx-background-color: #95a5a6; -fx-text-fill: white;");

        saveBtn.setOnAction(e -> {
            try {
                if (tankCombo.getValue() == null) {
                    showError("Please select a tank!");
                    return;
                }
                int tankId = tankCombo.getValue();
                String date = datePicker.getValue().toString();
                String description = descriptionArea.getText();

                if (description.isEmpty()) {
                    showError("Please enter a description!");
                    return;
                }

                addMaintenanceToDatabase(tankId, date, description);
                showSuccess("Maintenance record added successfully!");
                showMaintenance();
            } catch (SQLException ex) {
                showError("Error adding maintenance record: " + ex.getMessage());
            }
        });

        backBtn.setOnAction(e -> showMaintenance());

        buttonBox.getChildren().addAll(saveBtn, backBtn);

        centerContent.getChildren().addAll(title, form, buttonBox);
    }

    private void addMaintenanceToDatabase(int tankId, String date, String description) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO Maintenance (Tank_ID, Date, Description, Cost) VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, tankId);
            ps.setString(2, date);
            ps.setString(3, description);
            ps.setDouble(4, 0.0); // Default cost 0, can be updated via SQL
            ps.executeUpdate();
        }
    }

    private void loadMaintenance(TableView<MaintenanceFX> table) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Maintenance")) {
            while (rs.next()) {
                MaintenanceFX maintenance = new MaintenanceFX(
                    rs.getInt("Maintenance_ID"),
                    rs.getInt("Tank_ID"),
                    rs.getDate("Date").toString(),
                    rs.getString("Description")
                );
                table.getItems().add(maintenance);
            }
        }
    }

    // Helper methods
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Rainwater Harvesting Management System");
        alert.setContentText("Version 2.0 (JavaFX)\n\nManage your rainwater harvesting system efficiently!");
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setContentText("✅ " + message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText("❌ " + message);
        alert.showAndWait();
    }
}
