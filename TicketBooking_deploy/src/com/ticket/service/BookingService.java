package com.ticket.service;

import com.ticket.exceptions.*;
import com.ticket.model.*;
import com.ticket.repository.Repository;

public class BookingService implements Bookable {
    private final Repository<Booking> bookings = new Repository<>();
    private final EventService eventService;

    public BookingService(EventService eventService) { this.eventService = eventService; }

    @Override
    public Booking bookTicket(String user, int eventId, int seats)
            throws SoldOutException, DuplicateBookingException, InvalidRequestException {
        if (user.trim().isEmpty()) throw new InvalidRequestException("User name is required");
        if (!Bookable.isValidSeatCount(seats)) {
            throw new InvalidRequestException("Seats must be between 1 and " + MAX_SEATS);
        }
        Event event = eventService.findById(eventId);
        if (event == null) return null;

        for (var i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            if (b.getEvent() == event && b.getUser().getName().equalsIgnoreCase(user)) {
                throw new DuplicateBookingException(user + " already has a booking for " + event.getName());
            }
        }
        if (event.getAvailableSeats() < seats) {
            throw new SoldOutException("Only " + event.getAvailableSeats() + " seat(s) left");
        }

        int[] chosen = new int[seats];
        for (var i = 0; i < seats; i++) {
            chosen[i] = event.findFreeSeat(0);
            event.getSeat(chosen[i]).setBooked(true);
        }
        Booking booking = new Booking(new User(user), event, chosen, seats * event.getTicketPrice());
        bookings.add(booking);
        return booking;
    }

    public Booking findById(int id) {
        for (var i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).getId() == id) return bookings.get(i);
        }
        return null;
    }

    public boolean cancel(int id) {
        Booking booking = findById(id);
        if (booking == null) return false;
        for (var index : booking.getSeatIndexes()) {
            booking.getEvent().getSeat(index).setBooked(false);
        }
        bookings.remove(booking);
        return true;
    }
}
