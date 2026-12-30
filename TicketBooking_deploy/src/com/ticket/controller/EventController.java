package com.ticket.controller;

import com.ticket.api.*;
import com.ticket.enums.*;
import com.ticket.exceptions.InvalidRequestException;
import com.ticket.model.Event;
import com.ticket.service.EventService;

public class EventController {
    private final EventService service;

    public EventController(EventService service) { this.service = service; }

    public Response list() { return new Response(StatusCode.OK, service.listAll()); }

    public Response create(Request r) throws InvalidRequestException {
        EventType type;
        try {
            type = EventType.valueOf(r.get("type").toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidRequestException("Type must be CONCERT, WORKSHOP or SPORTS", e);
        }
        Event event = service.addEvent(type, r.get("name"), r.getDouble("price"), r.getInt("seats"));
        return new Response(StatusCode.CREATED, "Event #" + event.getId() + " added");
    }
}
