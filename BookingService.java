package service;

import discount.DiscountStrategy;
import exception.PaymentFailedException;
import model.Booking;
import model.BookingItem;
import model.Customer;
import model.Event;
import notification.NotificationChannel;
import payment.Payable;
import payment.Refundable;
import refund.RefundPolicy;
import repository.BookingRepository;

public class BookingService {
    private BookingRepository repository;
    private RefundPolicy refundPolicy;
    private NotificationChannel notificationChannel;
    private int counter;

    public BookingService(BookingRepository repository,
                          RefundPolicy refundPolicy,
                          NotificationChannel notificationChannel) {
        this.repository = repository;
        this.refundPolicy = refundPolicy;
        this.notificationChannel = notificationChannel;
        this.counter = 0;
    }

    public void setRefundPolicy(RefundPolicy refundPolicy) {
        this.refundPolicy = refundPolicy;
    }

    public void setNotificationChannel(NotificationChannel notificationChannel) {
        this.notificationChannel = notificationChannel;
    }

    public Booking createBooking(Customer customer) {
        counter++;
        String id = "B" + counter;
        Booking booking = new Booking(id, customer);
        repository.save(booking);
        return booking;
    }

    public void addItem(String bookingId, Event event, int quantity) {
        Booking booking = repository.findById(bookingId);
        BookingItem item = new BookingItem(event, quantity);
        booking.addItem(item);
    }

    public void applyDiscount(String bookingId, DiscountStrategy discountStrategy) {
        Booking booking = repository.findById(bookingId);
        booking.setDiscount(discountStrategy);
    }

    public double checkout(String bookingId, Payable paymentMethod) throws PaymentFailedException {
        Booking booking = repository.findById(bookingId);
        if (booking.isPaid()) {
            throw new IllegalStateException("Booking " + bookingId + " is already paid.");
        }

        double totalToPay = booking.calculateTotalAfterDiscount();
        boolean accepted = paymentMethod.pay(totalToPay);
        if (!accepted) {
            throw new PaymentFailedException("Payment declined for booking " + bookingId);
        }

        booking.setPaid(true);
        booking.setAmountPaid(totalToPay);

        String recipient = booking.getCustomer().getEmail();
        notificationChannel.send(recipient,
                "Booking " + bookingId + " confirmed. Amount paid: " + totalToPay);

        return totalToPay;
    }

    public void cancel(String bookingId, Refundable refundableMethod) {
        Booking booking = repository.findById(bookingId);
        if (!booking.isPaid()) {
            throw new IllegalStateException("Cannot cancel unpaid booking " + bookingId);
        }
        if (booking.isCancelled()) {
            throw new IllegalStateException("Booking " + bookingId + " is already cancelled.");
        }

        double refundAmount = refundPolicy.calculateRefund(booking.getAmountPaid());
        refundableMethod.refund(refundAmount);
        booking.setCancelled(true);

        String recipient = booking.getCustomer().getEmail();
        notificationChannel.send(recipient,
                "Booking " + bookingId + " cancelled. Refunded amount: " + refundAmount);
    }
}