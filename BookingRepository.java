package repository;

import java.util.ArrayList;
import model.Booking;

public interface BookingRepository {
    void save(Booking booking);
    Booking findById(String id);
    ArrayList<Booking> findAll();
}