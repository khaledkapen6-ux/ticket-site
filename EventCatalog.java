package model;

import java.util.ArrayList;

public class EventCatalog {
    private ArrayList<Event> events;

    public EventCatalog() {
        this.events = new ArrayList<Event>();
    }

    public void addEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null.");
        }
        events.add(event);
    }

    public Event findByCode(String eventCode) {
        for (Event event : events) {
            if (event.getEventCode().equals(eventCode)) {
                return event;
            }
        }
        return null;
    }

    public ArrayList<Event> getAllEvents() {
        return events;
    }
}