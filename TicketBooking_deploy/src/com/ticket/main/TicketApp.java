package com.ticket.main;

import com.ticket.api.*;
import com.ticket.enums.HttpMethod;
import com.ticket.threads.BookingThread;
import java.util.Scanner;

import static com.ticket.api.Request.field;

public class TicketApp {
    private static final Scanner in = new Scanner(System.in);
    private static final Router router = new Router();

    public static void main(String[] args) {
        seed();
        while (true) {
            System.out.println("\n===== TICKET BOOKING SYSTEM =====");
            System.out.println("1. View events      2. Add event (admin)");
            System.out.println("3. Book tickets     4. View booking");
            System.out.println("5. Cancel booking   6. Concurrent demo");
            System.out.println("0. Exit");
            String choice = ask("Choice: ");
            switch (choice) {
                case "1" -> send(new Request(HttpMethod.GET, "/events"));
                case "2" -> send(new Request(HttpMethod.POST, "/events",
                        field("type", ask("Type: ")), field("name", ask("Name: ")),
                        field("price", ask("Price: ")), field("seats", ask("Seats: "))));
                case "3" -> send(new Request(HttpMethod.POST, "/bookings",
                        field("user", ask("Your name: ")), field("eventId", ask("Event ID: ")),
                        field("seats", ask("Seats: "))));
                case "4" -> send(new Request(HttpMethod.GET, "/bookings/" + ask("Booking ID: ")));
                case "5" -> send(new Request(HttpMethod.DELETE, "/bookings/" + ask("Booking ID: ")));
                case "6" -> concurrentDemo();
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    private static void send(Request request) {
        System.out.println(router.handle(request));
    }

    private static void seed() {
        router.setLogging(false);
        addEvent("CONCERT", "Arijit Live", "1000", "50");
        addEvent("WORKSHOP", "Java Basics", "500", "3");
        addEvent("SPORTS", "City Derby", "300", "100");
        router.setLogging(true);
    }

    private static void addEvent(String type, String name, String price, String seats) {
        router.handle(new Request(HttpMethod.POST, "/events", field("type", type),
                field("name", name), field("price", price), field("seats", seats)));
    }

    private static void concurrentDemo() {
        BookingThread[] threads = {
            new BookingThread(router, "Asha", 1, 100),
            new BookingThread(router, "Ravi", 2, 300),
            new BookingThread(router, "Meena", 3, 500)
        };
        threads[0].setPriority(Thread.MAX_PRIORITY);
        threads[2].setPriority(Thread.MIN_PRIORITY);
        for (var t : threads) t.start();
        for (var t : threads) System.out.println(t.getName() + " alive: " + t.isAlive());
        try {
            for (var t : threads) t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        for (var t : threads) {
            System.out.println(t.getName() + " (priority " + t.getPriority() + ", alive "
                    + t.isAlive() + ")\n  " + t.getResponse());
        }
    }
}
