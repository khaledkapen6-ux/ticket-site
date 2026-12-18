import discount.DiscountStrategy;
import discount.PercentageDiscount;
import exception.PaymentFailedException;
import model.Booking;
import model.Concert;
import model.Customer;
import model.EventCatalog;
import notification.EmailNotification;
import notification.NotificationChannel;
import notification.SmsNotification;
import payment.CreditCardPayment;
import payment.Payable;
import payment.WalletPayment;
import refund.FullRefundPolicy;
import refund.HalfRefundPolicy;
import refund.RefundPolicy;
import repository.BookingRepository;
import repository.InMemoryBookingRepository;
import service.BookingService;

public class Main {
    public static void main(String[] args) {
        EventCatalog catalog = new EventCatalog();
        Concert concert = new Concert("CNC-01", "Summer Night Concert", 400.00, "Artist X", 100.00);
        catalog.addEvent(concert);

        System.out.println("=== TEST 1: Normal Booking + Full Refund + Email ===");
        BookingRepository repo1 = new InMemoryBookingRepository();
        RefundPolicy fullRefund = new FullRefundPolicy();
        NotificationChannel emailChannel = new EmailNotification();
        BookingService service1 = new BookingService(repo1, fullRefund, emailChannel);

        Customer customer1 = new Customer("Hassan Ali", "hassan@example.com", "01000000001");
        Booking b1 = service1.createBooking(customer1);
        service1.addItem(b1.getBookingId(), catalog.findByCode("CNC-01"), 2);

        DiscountStrategy tenPercent = new PercentageDiscount(10.0);
        service1.applyDiscount(b1.getBookingId(), tenPercent);

        System.out.println("Ticket price: " + concert.calculateTicketPrice());
        System.out.println("Original total: " + b1.calculateOriginalTotal());
        System.out.println("Total after discount: " + b1.calculateTotalAfterDiscount());

        CreditCardPayment cardPayment = new CreditCardPayment("1234567812345678", "Hassan Ali");
        try {
            double paid1 = service1.checkout(b1.getBookingId(), cardPayment);
            System.out.println("Paid amount: " + paid1 + " | Paid flag: " + b1.isPaid());

            service1.cancel(b1.getBookingId(), cardPayment);
            System.out.println("Cancelled flag: " + b1.isCancelled());

            service1.cancel(b1.getBookingId(), cardPayment);
        } catch (PaymentFailedException e) {
            System.out.println("Payment error: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("Expected IllegalStateException on second cancel: " + e.getMessage());
        }

        System.out.println("\n=== TEST 2: Swap Test (Wallet + Half Refund + SMS) ===");
        BookingRepository repo2 = new InMemoryBookingRepository();
        RefundPolicy halfRefund = new HalfRefundPolicy();
        NotificationChannel smsChannel = new SmsNotification();
        BookingService service2 = new BookingService(repo2, halfRefund, smsChannel);

        Customer customer2 = new Customer("Mona Samir", "mona@example.com", "01000000002");
        Booking b2 = service2.createBooking(customer2);
        service2.addItem(b2.getBookingId(), catalog.findByCode("CNC-01"), 2);
        service2.applyDiscount(b2.getBookingId(), new PercentageDiscount(10.0));

        WalletPayment wallet2 = new WalletPayment(2000.00);
        try {
            double paid2 = service2.checkout(b2.getBookingId(), wallet2);
            System.out.println("Paid amount: " + paid2 + " | Paid flag: " + b2.isPaid());

            service2.cancel(b2.getBookingId(), wallet2);
            System.out.println("Cancelled flag: " + b2.isCancelled());
        } catch (PaymentFailedException e) {
            System.out.println("Payment error: " + e.getMessage());
        }

        System.out.println("\n=== TEST 3: Failed Payment (Low Wallet Balance) ===");
        BookingRepository repo3 = new InMemoryBookingRepository();
        BookingService service3 = new BookingService(repo3, new FullRefundPolicy(), new EmailNotification());

        Customer customer3 = new Customer("Omar Khaled", "omar@example.com", "01000000003");
        Booking b3 = service3.createBooking(customer3);
        service3.addItem(b3.getBookingId(), catalog.findByCode("CNC-01"), 2);
        service3.applyDiscount(b3.getBookingId(), new PercentageDiscount(10.0));

        Payable lowBalanceWallet = new WalletPayment(100.00);
        try {
            service3.checkout(b3.getBookingId(), lowBalanceWallet);
        } catch (PaymentFailedException e) {
            System.out.println("Expected PaymentFailedException: " + e.getMessage());
            System.out.println("Booking paid status after failure: " + b3.isPaid());
        }
    }
}