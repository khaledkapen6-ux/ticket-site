package payment;

public class CashPayment implements Payable {
    @Override
    public boolean pay(double amount) {
        System.out.println("Paid " + amount + " in Cash.");
        return true;
    }
}