package com.ticket.service;

import com.ticket.exceptions.*;
import com.ticket.model.Booking;

public interface Bookable {
    int MAX_SEATS = 6;

    Booking bookTicket(String user, int eventId, int seats)
            throws SoldOutException, DuplicateBookingException, InvalidRequestException;

    /** Overload: books a single seat. */
    default Booking bookTicket(String user, int eventId)
            throws SoldOutException, DuplicateBookingException, InvalidRequestException {
        return bookTicket(user, eventId, 1);
    }

    static boolean isValidSeatCount(int seats) { return isPositive(seats) && seats <= MAX_SEATS; }

    private static boolean isPositive(int n) { return n > 0; }
}
