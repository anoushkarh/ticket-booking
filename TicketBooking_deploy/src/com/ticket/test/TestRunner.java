package com.ticket.test;

import com.ticket.api.*;
import com.ticket.enums.HttpMethod;
import com.ticket.threads.BookingThread;

import static com.ticket.api.Request.field;
import static com.ticket.enums.HttpMethod.*;

public class TestRunner {
    private static final Router router = new Router();
    private static int passed, total;

    public static void main(String[] args) throws InterruptedException {
        router.setLogging(false);
        System.out.println("ID    Test case                      Expected  Actual  Result");
        System.out.println("------------------------------------------------------------");
        check("Add concert event", 201, event("CONCERT", "Live", "1000", "10"));
        check("Add workshop (3 seats)", 201, event("WORKSHOP", "Java", "500", "3"));
        check("Add sports event", 201, event("SPORTS", "Derby", "300", "10"));
        check("Invalid event type", 400, event("MOVIE", "X", "100", "5"));
        check("Negative price", 400, event("CONCERT", "X", "-5", "5"));
        check("Non-numeric price", 400, event("CONCERT", "X", "abc", "5"));
        check("List all events", 200, send(GET, "/events"));
        check("Book 2 seats", 201, book("Asha", "1", "2"));
        check("Duplicate booking", 409, book("asha", "1", "1"));
        check("Zero seats", 400, book("Ravi", "1", "0"));
        check("More than 6 seats", 400, book("Ravi", "1", "7"));
        check("Seats not a number", 400, book("Ravi", "1", "two"));
        check("Empty user name", 400, book("  ", "1", "1"));
        check("Unknown event", 404, book("Ravi", "99", "1"));
        check("Fill the workshop", 201, book("Ravi", "2", "3"));
        check("Book sold-out event", 409, book("Meena", "2", "1"));
        check("View booking", 200, send(GET, "/bookings/1001"));
        check("View unknown booking", 404, send(GET, "/bookings/5555"));
        check("Non-numeric booking ID", 400, send(GET, "/bookings/abc"));
        check("Cancel booking", 200, send(DELETE, "/bookings/1002"));
        check("Cancel same booking again", 404, send(DELETE, "/bookings/1002"));
        check("Rebook released seat", 201, book("Meena", "2", "1"));
        check("Unknown route", 404, send(GET, "/users"));
        check("Wrong method on route", 404, send(DELETE, "/events"));

        BookingThread a = new BookingThread(router, "Tina", 1, 100);
        BookingThread b = new BookingThread(router, "John", 3, 300);
        a.start();
        b.start();
        a.join();
        b.join();
        check("Thread booking: Tina", 201, a.getResponse());
        check("Thread booking: John", 201, b.getResponse());

        System.out.println("------------------------------------------------------------");
        System.out.println("Passed " + passed + " of " + total + " test cases");
        if (passed != total) System.exit(1);
    }

    private static Response send(HttpMethod method, String path) {
        return router.handle(new Request(method, path));
    }

    private static Response event(String type, String name, String price, String seats) {
        return router.handle(new Request(POST, "/events", field("type", type),
                field("name", name), field("price", price), field("seats", seats)));
    }

    private static Response book(String user, String eventId, String seats) {
        return router.handle(new Request(POST, "/bookings", field("user", user),
                field("eventId", eventId), field("seats", seats)));
    }

    private static void check(String name, int expected, Response response) {
        int actual = response.getStatus().getCode();
        total++;
        if (actual == expected) passed++;
        System.out.printf("TC%02d  %-30s %-9d %-7d %s%n", total, name, expected, actual,
                actual == expected ? "PASS" : "FAIL");
    }
}
