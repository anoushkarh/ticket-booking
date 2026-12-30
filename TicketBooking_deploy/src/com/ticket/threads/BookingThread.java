package com.ticket.threads;

import com.ticket.api.*;
import com.ticket.enums.HttpMethod;

import static com.ticket.api.Request.field;

public class BookingThread extends Thread {
    private final Router router;
    private final String user;
    private final int eventId;
    private final int delayMs;
    private Response response;

    public BookingThread(Router router, String user, int eventId, int delayMs) {
        super("Thread-" + user);
        this.router = router;
        this.user = user;
        this.eventId = eventId;
        this.delayMs = delayMs;
    }

    @Override
    public void run() {
        try {
            // Staggered delay so the threads do not write shared data at the same moment
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            return;
        }
        response = router.handle(new Request(HttpMethod.POST, "/bookings",
                field("user", user), field("eventId", String.valueOf(eventId)), field("seats", "1")));
    }

    public Response getResponse() { return response; }
}
