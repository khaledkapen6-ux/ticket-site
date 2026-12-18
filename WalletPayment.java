package payment;

public class WalletPayment implements Payable, Refundable {
    private double balance;

    public WalletPayment(double balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("Wallet balance cannot be negative.");
        }
        this.balance = balance;
    }

    public double getBalance() {
        return balance;
    }

    @Override
    public boolean pay(double amount) {
        if (amount < 0 || balance < amount) {
            return false;
        }
        balance -= amount;
        System.out.println("Paid " + amount + " via Wallet. Remaining balance: " + balance);
        return true;
    }

    @Override
    public void refund(double amount) {
        balance += amount;
        System.out.println("Refunded " + amount + " back to Wallet. New balance: " + balance);
    }
}