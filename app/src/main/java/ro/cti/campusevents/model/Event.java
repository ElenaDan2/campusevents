package ro.cti.campusevents.model;

public class Event {
    private final String name;
    private final int availableSeats;
    private final double price;
    private final boolean indoor;
    private final long dateMillis;
    private final double latitude;
    private final double longitude;
    private final String location;

    public Event(String name, int availableSeats, double price, boolean indoor, long dateMillis, double latitude, double longitude, String location) {
        this.name = name;
        this.availableSeats = availableSeats;
        this.price = price;
        this.indoor = indoor;
        this.dateMillis = dateMillis;
        this.latitude = latitude;
        this.longitude = longitude;
        this.location = location;
    }

    public String getName() { return name; }
    public int getAvailableSeats() { return availableSeats; }
    public double getPrice() { return price; }
    public boolean isIndoor() { return indoor; }
    public long getDateMillis() { return dateMillis; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getLocation() { return location; }

    @Override
    public String toString() { return name; }
}