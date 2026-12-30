package com.ticket.model;

import com.ticket.enums.EventType;

public abstract class Event {
    /** Inner class: one seat of this event. */
    public class Seat {
        private final int number;
        private boolean booked;

        Seat(int number) { this.number = number; }

        public int getNumber() { return number; }
        public boolean isBooked() { return booked; }
        public void setBooked(boolean booked) { this.booked = booked; }
    }

    private final int id;
    private final String name;
    protected final double basePrice;
    private final Seat[] seats;

    protected Event(int id, String name, double basePrice, int totalSeats) {
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
        this.seats = new Seat[totalSeats];
        for (var i = 0; i < totalSeats; i++) {
            seats[i] = new Seat(i + 1);
        }
    }

    public abstract double getTicketPrice();
    public abstract EventType getType();

    public int getId() { return id; }
    public String getName() { return name; }
    public Seat getSeat(int index) { return seats[index]; }
    public int getTotalSeats() { return seats.length; }

    public int getAvailableSeats() {
        int free = 0;
        for (var seat : seats) {
            if (!seat.isBooked()) free++;
        }
        return free;
    }

    /** Recursive search for the next free seat; returns -1 if none. */
    public int findFreeSeat(int index) {
        if (index >= seats.length) return -1;
        if (!seats[index].isBooked()) return index;
        return findFreeSeat(index + 1);
    }

    @Override
    public String toString() {
        return String.format("#%d %-13s %-8s Rs.%7.2f  seats %d/%d",
                id, name, getType(), getTicketPrice(), getAvailableSeats(), seats.length);
    }
}
