package com.ticket.service;

import com.ticket.enums.EventType;
import com.ticket.exceptions.InvalidRequestException;
import com.ticket.model.*;
import com.ticket.repository.Repository;

public class EventService {
    private final Repository<Event> events = new Repository<>();
    private int nextId = 1;

    public Event addEvent(EventType type, String name, double price, int seats)
            throws InvalidRequestException {
        if (name.trim().isEmpty() || !(price > 0) || seats <= 0 || seats > 1000) {
            throw new InvalidRequestException("Name required, price > 0, seats 1-1000");
        }
        Event event = switch (type) {
            case CONCERT -> new Concert(nextId, name, price, seats);
            case WORKSHOP -> new Workshop(nextId, name, price, seats);
            case SPORTS -> new Sports(nextId, name, price, seats);
        };
        nextId++;
        events.add(event);
        return event;
    }

    public Event findById(int id) {
        for (var i = 0; i < events.size(); i++) {
            if (events.get(i).getId() == id) return events.get(i);
        }
        return null;
    }

    public String listAll() {
        StringBuilder out = new StringBuilder();
        for (var i = 0; i < events.size(); i++) out.append("\n  ").append(events.get(i));
        return out.toString();
    }
}
