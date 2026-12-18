package model;

public class Conference extends Event {
    private int days;
    private double mealFeePerDay;

    public Conference(String eventCode, String title, double basePrice, int days, double mealFeePerDay) {
        super(eventCode, title, basePrice);
        setDays(days);
        setMealFeePerDay(mealFeePerDay);
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("Days must be greater than zero.");
        }
        this.days = days;
    }

    public double getMealFeePerDay() {
        return mealFeePerDay;
    }

    public void setMealFeePerDay(double mealFeePerDay) {
        if (mealFeePerDay < 0) {
            throw new IllegalArgumentException("Meal fee per day cannot be negative.");
        }
        this.mealFeePerDay = mealFeePerDay;
    }

    @Override
    public double calculateTicketPrice() {
        double price = getBasePrice() + (days * mealFeePerDay);
        return price < 0 ? 0.0 : price;
    }
}