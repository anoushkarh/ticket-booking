package com.ticket.model;

import com.ticket.enums.EventType;

public class Concert extends Event {
    public Concert(int id, String name, double price, int seats) { super(id, name, price, seats); }

    @Override
    public double getTicketPrice() { return basePrice * 1.20; }   // 20% stage charge

    @Override
    public EventType getType() { return EventType.CONCERT; }
}
