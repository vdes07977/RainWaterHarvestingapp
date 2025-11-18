public class RainEventFX {
    private final int eventId;
    private final String date;
    private final double rainfallAmount;
    private final int collectedWater;

    public RainEventFX(int eventId, String date, double rainfallAmount, int collectedWater) {
        this.eventId = eventId;
        this.date = date;
        this.rainfallAmount = rainfallAmount;
        this.collectedWater = collectedWater;
    }

    public int getEventId() { return eventId; }
    public String getDate() { return date; }
    public double getRainfallAmount() { return rainfallAmount; }
    public int getCollectedWater() { return collectedWater; }
}
