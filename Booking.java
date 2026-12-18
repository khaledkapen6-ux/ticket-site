package model;

import discount.DiscountStrategy;
import discount.NoDiscount;
import java.util.ArrayList;

public class Booking {
    private String bookingId;
    private Customer customer;
    private ArrayList<BookingItem> items;
    private DiscountStrategy discount;
    private boolean paid;
    private boolean cancelled;
    private double amountPaid;

    public Booking(String bookingId, Customer customer) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.items = new ArrayList<BookingItem>();
        this.discount = new NoDiscount();
        this.paid = false;
        this.cancelled = false;
        this.amountPaid = 0.0;
    }

    public String getBookingId() {
        return bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public ArrayList<BookingItem> getItems() {
        return items;
    }

    public void addItem(BookingItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Booking item cannot be null.");
        }
        items.add(item);
    }

    public DiscountStrategy getDiscount() {
        return discount;
    }

    public void setDiscount(DiscountStrategy discount) {
        if (discount == null) {
            throw new IllegalArgumentException("Discount strategy cannot be null.");
        }
        this.discount = discount;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public double calculateOriginalTotal() {
        double total = 0.0;
        for (BookingItem item : items) {
            total += item.getEvent().calculateTicketPrice() * item.getQuantity();
        }
        return total;
    }

    public double calculateTotalAfterDiscount() {
        double originalTotal = calculateOriginalTotal();
        double finalTotal = discount.apply(originalTotal);
        return finalTotal < 0.0 ? 0.0 : finalTotal;
    }
}