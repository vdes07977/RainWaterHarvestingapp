public class MaintenanceFX {
    private final int maintenanceId;
    private final int tankId;
    private final String date;
    private final String type;

    public MaintenanceFX(int maintenanceId, int tankId, String date, String type) {
        this.maintenanceId = maintenanceId;
        this.tankId = tankId;
        this.date = date;
        this.type = type;
    }

    public int getMaintenanceId() { return maintenanceId; }
    public int getTankId() { return tankId; }
    public String getDate() { return date; }
    public String getType() { return type; }
}
