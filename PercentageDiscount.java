package discount;

public class PercentageDiscount implements DiscountStrategy {
    private double percentage;

    public PercentageDiscount(double percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
        this.percentage = percentage;
    }

    @Override
    public double apply(double originalTotal) {
        double discounted = originalTotal - (originalTotal * (percentage / 100.0));
        return discounted < 0.0 ? 0.0 : discounted;
    }
}