package com.ticket.controller;

import com.ticket.api.*;
import com.ticket.enums.StatusCode;
import com.ticket.exceptions.*;
import com.ticket.model.Booking;
import com.ticket.service.BookingService;

public class BookingController {
    private final BookingService service;

    public BookingController(BookingService service) { this.service = service; }

    public Response create(Request r)
            throws InvalidRequestException, SoldOutException, DuplicateBookingException {
        Booking b = service.bookTicket(r.get("user"), r.getInt("eventId"), r.getInt("seats"));
        if (b == null) return new Response(StatusCode.NOT_FOUND, "Event not found");
        return new Response(StatusCode.CREATED, b.toString());
    }

    public Response view(int id) {
        Booking b = service.findById(id);
        if (b == null) return new Response(StatusCode.NOT_FOUND, "Booking not found");
        return new Response(StatusCode.OK, b.toString());
    }

    public Response cancel(int id) {
        if (!service.cancel(id)) return new Response(StatusCode.NOT_FOUND, "Booking not found");
        return new Response(StatusCode.OK, "Booking " + id + " cancelled");
    }
}
