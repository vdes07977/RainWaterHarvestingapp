public class Tank {
    private final int id;
    private final int capacity;
    private final String location;
    private final String type;

    public Tank(int id, int capacity, String location, String type) {
        this.id = id;
        this.capacity = capacity;
        this.location = location;
        this.type = type;
    }

    public int getId() { return id; }
    public int getCapacity() { return capacity; }
    public String getLocation() { return location; }
    public String getType() { return type; }

    @Override
    public String toString() {
        return id + " | " + location + " | " + type + " | " + capacity + "L";
    }
}
