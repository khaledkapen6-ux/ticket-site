package refund;

public class HalfRefundPolicy implements RefundPolicy {
    @Override
    public double calculateRefund(double amountPaid) {
        return amountPaid * 0.5;
    }
}