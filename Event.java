package model;

public abstract class Event {
    private final String eventCode;
    private final String title;
    private final double basePrice;

    public Event(String eventCode, String title, double basePrice) {
        if (eventCode == null || eventCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Event code cannot be empty.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Event title cannot be empty.");
        }
        if (basePrice < 0) {
            throw new IllegalArgumentException("Base price cannot be negative.");
        }
        this.eventCode = eventCode;
        this.title = title;
        this.basePrice = basePrice;
    }

    public String getEventCode() {
        return eventCode;
    }

    public String getTitle() {
        return title;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public abstract double calculateTicketPrice();
}