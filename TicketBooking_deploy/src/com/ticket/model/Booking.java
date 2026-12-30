package com.ticket.model;

public class Booking {
    private static int counter = 1000;   // shared booking-ID counter

    private final int id;
    private final User user;
    private final Event event;
    private final int[] seatIndexes;
    private final double total;

    public Booking(User user, Event event, int[] seatIndexes, double total) {
        this.id = ++counter;
        this.user = user;
        this.event = event;
        this.seatIndexes = seatIndexes;
        this.total = total;
    }

    public int getId() { return id; }
    public User getUser() { return user; }
    public Event getEvent() { return event; }
    public int[] getSeatIndexes() { return seatIndexes; }
    public double getTotal() { return total; }

    @Override
    public String toString() {
        StringBuilder list = new StringBuilder();
        for (var index : seatIndexes) list.append(index + 1).append(' ');
        return String.format("Booking %d | %s | %s | seats: %s| Rs.%.2f",
                id, user.getName(), event.getName(), list, total);
    }
}
