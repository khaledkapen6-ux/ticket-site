package model;

public class SportsMatch extends Event {
    private String homeTeam;
    private String awayTeam;
    private double stadiumSurcharge;

    public SportsMatch(String eventCode, String title, double basePrice,
                       String homeTeam, String awayTeam, double stadiumSurcharge) {
        super(eventCode, title, basePrice);
        setHomeTeam(homeTeam);
        setAwayTeam(awayTeam);
        setStadiumSurcharge(stadiumSurcharge);
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public void setHomeTeam(String homeTeam) {
        if (homeTeam == null || homeTeam.trim().isEmpty()) {
            throw new IllegalArgumentException("Home team cannot be empty.");
        }
        this.homeTeam = homeTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public void setAwayTeam(String awayTeam) {
        if (awayTeam == null || awayTeam.trim().isEmpty()) {
            throw new IllegalArgumentException("Away team cannot be empty.");
        }
        this.awayTeam = awayTeam;
    }

    public double getStadiumSurcharge() {
        return stadiumSurcharge;
    }

    public void setStadiumSurcharge(double stadiumSurcharge) {
        if (stadiumSurcharge < 0) {
            throw new IllegalArgumentException("Stadium surcharge cannot be negative.");
        }
        this.stadiumSurcharge = stadiumSurcharge;
    }

    @Override
    public double calculateTicketPrice() {
        double price = getBasePrice() + stadiumSurcharge;
        return price < 0 ? 0.0 : price;
    }
}