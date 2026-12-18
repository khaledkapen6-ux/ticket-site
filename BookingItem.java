package model;

public class BookingItem {
    private Event event;
    private int quantity;

    public BookingItem(Event event, int quantity) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null.");
        }
        setQuantity(quantity);
        this.event = event;
    }

    public Event getEvent() {
        return event;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return event.calculateTicketPrice() * quantity;
    }
}