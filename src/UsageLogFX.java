public class UsageLogFX {
    private final int usageId;
    private final int tankId;
    private final String date;
    private final int quantity;

    public UsageLogFX(int usageId, int tankId, String date, int quantity) {
        this.usageId = usageId;
        this.tankId = tankId;
        this.date = date;
        this.quantity = quantity;
    }

    public int getUsageId() { return usageId; }
    public int getTankId() { return tankId; }
    public String getDate() { return date; }
    public int getQuantity() { return quantity; }
}
