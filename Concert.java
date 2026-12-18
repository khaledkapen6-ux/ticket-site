package model;

public class Concert extends Event {
    private String artist;
    private double stageFee;

    public Concert(String eventCode, String title, double basePrice, String artist, double stageFee) {
        super(eventCode, title, basePrice);
        setArtist(artist);
        setStageFee(stageFee);
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        if (artist == null || artist.trim().isEmpty()) {
            throw new IllegalArgumentException("Artist name cannot be empty.");
        }
        this.artist = artist;
    }

    public double getStageFee() {
        return stageFee;
    }

    public void setStageFee(double stageFee) {
        if (stageFee < 0) {
            throw new IllegalArgumentException("Stage fee cannot be negative.");
        }
        this.stageFee = stageFee;
    }

    @Override
    public double calculateTicketPrice() {
        double price = getBasePrice() + stageFee;
        return price < 0 ? 0.0 : price;
    }
}