package com.ticket.model;

import com.ticket.enums.EventType;

public class Workshop extends Event {
    public Workshop(int id, String name, double price, int seats) { super(id, name, price, seats); }

    @Override
    public double getTicketPrice() { return basePrice; }

    @Override
    public EventType getType() { return EventType.WORKSHOP; }
}
