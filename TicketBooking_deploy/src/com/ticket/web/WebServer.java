package com.ticket.web;

import com.sun.net.httpserver.*;
import com.ticket.api.Request;
import com.ticket.api.Response;
import com.ticket.api.Router;
import com.ticket.enums.HttpMethod;
import com.ticket.repository.Pair;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

import static com.ticket.api.Request.field;

/** Connects the browser to the same Router used by the console app. */
public class WebServer {
    private static final Router router = new Router();

    public static void main(String[] args) throws IOException {
        seed("CONCERT", "Arijit Live", "1000", "50");
        seed("WORKSHOP", "Java Basics", "500", "3");
        seed("SPORTS", "City Derby", "300", "100");

        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", WebServer::page);
        server.createContext("/api/", WebServer::api);
        server.start();   // default executor: one request at a time
        System.out.println("Open http://localhost:" + port);
    }

    private static void seed(String type, String name, String price, String seats) {
        router.handle(new Request(HttpMethod.POST, "/events", field("type", type),
                field("name", name), field("price", price), field("seats", seats)));
    }

    private static void page(HttpExchange x) throws IOException {
        send(x, 200, "text/html", Files.readAllBytes(Path.of("web/index.html")));
    }

    @SuppressWarnings("unchecked")
    private static void api(HttpExchange x) throws IOException {
        String form = new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String[] parts = form.isEmpty() ? new String[0] : form.split("&");
        Pair<String, String>[] data = new Pair[parts.length];
        Response response;
        try {
            for (var i = 0; i < parts.length; i++) {
                String[] kv = parts[i].split("=", 2);
                data[i] = field(decode(kv[0]), kv.length > 1 ? decode(kv[1]) : "");
            }
            HttpMethod method = HttpMethod.valueOf(x.getRequestMethod());
            String path = x.getRequestURI().getPath().substring("/api".length());
            response = router.handle(new Request(method, path, data));
        } catch (IllegalArgumentException e) {
            send(x, 400, "text/plain", "Bad request".getBytes(StandardCharsets.UTF_8));
            return;
        }
        send(x, response.getStatus().getCode(), "text/plain",
                response.getBody().getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String s) { return URLDecoder.decode(s, StandardCharsets.UTF_8); }

    private static void send(HttpExchange x, int code, String type, byte[] body) throws IOException {
        x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        x.sendResponseHeaders(code, body.length);
        x.getResponseBody().write(body);
        x.close();
    }
}
