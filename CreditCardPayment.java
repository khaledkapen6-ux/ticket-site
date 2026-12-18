package payment;

public class CreditCardPayment implements Payable, Refundable {
    private String cardNumber;
    private String cardHolderName;

    public CreditCardPayment(String cardNumber, String cardHolderName) {
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
    }

    @Override
    public boolean pay(double amount) {
        if (cardNumber == null || !cardNumber.matches("\\d{16}") || amount < 0) {
            return false;
        }
        System.out.println("Paid " + amount + " via Credit Card (" + cardHolderName + ").");
        return true;
    }

    @Override
    public void refund(double amount) {
        System.out.println("Refunded " + amount + " back to Credit Card (" + cardHolderName + ").");
    }
}