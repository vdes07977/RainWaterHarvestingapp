import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

public class TankVisualizer extends VBox {
    private int tankId;
    private String location;
    private String type;
    private int capacity;
    private int usedWater;
    private Rectangle waterLevel;
    private Text percentageText;
    private Timeline fillAnimation;

    public TankVisualizer(int tankId, String location, String type, int capacity, int usedWater) {
        this.tankId = tankId;
        this.location = location;
        this.type = type;
        this.capacity = capacity;
        this.usedWater = usedWater;

        this.setStyle("-fx-border-color: #ddd; -fx-border-radius: 8; -fx-background-color: #f9f9f9;");
        this.setPadding(new Insets(15));
        this.setSpacing(10);
        this.setPrefWidth(280);

        // Tank header with location and type
        HBox headerBox = new HBox(10);
        headerBox.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Text locationText = new Text("🏢 " + location);
        locationText.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        locationText.setFill(Color.web("#333333"));

        Text typeText = new Text("(" + type + ")");
        typeText.setFont(Font.font("Arial", 12));
        typeText.setFill(Color.web("#666666"));

        headerBox.getChildren().addAll(locationText, typeText);

        // Tank visualization container
        HBox tankContainer = new HBox(15);
        tankContainer.setAlignment(Pos.CENTER_LEFT);

        // Tank visual (3D-like)
        VBox tankVisual = createTankVisual();

        // Info section
        VBox infoBox = new VBox(8);
        infoBox.setPrefWidth(140);

        Text capacityLabel = new Text("Capacity: " + capacity + " L");
        capacityLabel.setFont(Font.font("Arial", 11));
        capacityLabel.setFill(Color.web("#555555"));

        Text usedLabel = new Text("Used: " + usedWater + " L");
        usedLabel.setFont(Font.font("Arial", 11));
        usedLabel.setFill(Color.web("#555555"));

        int availableWater = capacity - usedWater;
        Text availableLabel = new Text("Available: " + availableWater + " L");
        availableLabel.setFont(Font.font("Arial", 11));
        availableLabel.setFill(Color.web("#2ecc71"));

        percentageText = new Text();
        percentageText.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        updatePercentageText();

        infoBox.getChildren().addAll(capacityLabel, usedLabel, availableLabel, percentageText);

        tankContainer.getChildren().addAll(tankVisual, infoBox);

        this.getChildren().addAll(headerBox, tankContainer);
    }

    private VBox createTankVisual() {
        VBox tank = new VBox();
        tank.setPrefWidth(80);
        tank.setPrefHeight(150);
        tank.setAlignment(Pos.BOTTOM_CENTER);
        tank.setStyle("-fx-border-color: #333; -fx-border-width: 2; -fx-background-color: white;");

        // Water level rectangle
        waterLevel = new Rectangle(76, 0);
        waterLevel.setFill(Color.web("#3498db"));
        updateWaterLevel();

        // Animate water fill on creation
        animateWaterFill();

        tank.getChildren().add(waterLevel);
        return tank;
    }

    private void updateWaterLevel() {
        double fillPercentage = (double) usedWater / capacity;
        double fillHeight = 146 * fillPercentage;
        waterLevel.setHeight(fillHeight);
    }

    private void updatePercentageText() {
        double fillPercentage = (double) usedWater / capacity * 100;
        percentageText.setText(String.format("%.1f%% Full", fillPercentage));

        // Color gradient based on fill level
        if (fillPercentage > 80) {
            percentageText.setFill(Color.web("#e74c3c")); // Red
        } else if (fillPercentage > 50) {
            percentageText.setFill(Color.web("#f39c12")); // Orange
        } else {
            percentageText.setFill(Color.web("#2ecc71")); // Green
        }
    }

    private void animateWaterFill() {
        fillAnimation = new Timeline();
        fillAnimation.setCycleCount(1);

        KeyFrame endFrame = new KeyFrame(Duration.millis(1500), event -> updateWaterLevel());
        fillAnimation.getKeyFrames().add(endFrame);

        // Smooth animation of water level
        Timeline smoothFill = new Timeline();
        smoothFill.setCycleCount(1);

        final int steps = 60;
        for (int i = 0; i <= steps; i++) {
            final int step = i;
            KeyFrame frame = new KeyFrame(
                Duration.millis((1500.0 / steps) * i),
                event -> {
                    double progress = (double) step / steps;
                    double fillPercentage = (double) usedWater / capacity;
                    double fillHeight = 146 * fillPercentage * progress;
                    waterLevel.setHeight(fillHeight);
                }
            );
            smoothFill.getKeyFrames().add(frame);
        }

        smoothFill.play();
    }

    public void updateWater(int newUsedWater) {
        this.usedWater = newUsedWater;
        updateWaterLevel();
        updatePercentageText();
        animateWaterFill();
    }

    public int getTankId() {
        return tankId;
    }

    public String getLocation() {
        return location;
    }

    public String getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getUsedWater() {
        return usedWater;
    }
}
