package com.ticket.api;

import com.ticket.controller.*;
import com.ticket.enums.*;
import com.ticket.exceptions.*;
import com.ticket.service.*;

public class Router {
    private final EventController events;
    private final BookingController bookings;
    private boolean logging = true;

    public Router() {
        EventService eventService = new EventService();
        events = new EventController(eventService);
        bookings = new BookingController(new BookingService(eventService));
    }

    public void setLogging(boolean logging) { this.logging = logging; }

    public Response handle(Request request) {
        Response response;
        try {
            response = route(request);
        } catch (InvalidRouteException e) {
            response = new Response(StatusCode.NOT_FOUND, e.getMessage());
        } catch (InvalidRequestException e) {
            response = new Response(StatusCode.BAD_REQUEST, e.getMessage());
        } catch (SoldOutException | DuplicateBookingException e) {
            response = new Response(StatusCode.CONFLICT, e.getMessage());
        }
        if (logging) {
            System.out.println("[LOG] " + request.getMethod() + " " + request.getPath()
                    + " -> " + response.getStatus().getCode());
        }
        return response;
    }

    private Response route(Request r) throws InvalidRouteException, InvalidRequestException,
            SoldOutException, DuplicateBookingException {
        HttpMethod method = r.getMethod();
        String path = r.getPath();
        if (path.equals("/events")) {
            if (method == HttpMethod.GET) return events.list();
            if (method == HttpMethod.POST) return events.create(r);
        } else if (path.equals("/bookings") && method == HttpMethod.POST) {
            return bookings.create(r);
        } else if (path.startsWith("/bookings/")) {
            int id;
            try {
                id = Integer.parseInt(path.substring("/bookings/".length()));
            } catch (NumberFormatException e) {
                throw new InvalidRequestException("Booking ID must be a number", e);
            }
            if (method == HttpMethod.GET) return bookings.view(id);
            if (method == HttpMethod.DELETE) return bookings.cancel(id);
        }
        throw new InvalidRouteException("No route for " + method + " " + path);
    }
}
