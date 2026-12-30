package com.ticket.model;

import com.ticket.enums.EventType;

public class Sports extends Event {
    public Sports(int id, String name, double price, int seats) { super(id, name, price, seats); }

    @Override
    public double getTicketPrice() { return basePrice + 50; }     // stadium fee

    @Override
    public EventType getType() { return EventType.SPORTS; }
}
