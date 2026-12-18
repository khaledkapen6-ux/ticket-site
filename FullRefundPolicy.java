package refund;

public class FullRefundPolicy implements RefundPolicy {
    @Override
    public double calculateRefund(double amountPaid) {
        return amountPaid;
    }
}