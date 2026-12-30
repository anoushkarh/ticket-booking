package com.ticket.api;

import com.ticket.enums.HttpMethod;
import com.ticket.exceptions.InvalidRequestException;
import com.ticket.repository.Pair;

public class Request {
    private final HttpMethod method;
    private final String path;
    private final Pair<String, String>[] data;

    @SafeVarargs
    public Request(HttpMethod method, String path, Pair<String, String>... data) {
        this.method = method;
        this.path = path;
        this.data = data;
    }

    public static Pair<String, String> field(String key, String value) {
        return new Pair<>(key, value);
    }

    public HttpMethod getMethod() { return method; }
    public String getPath() { return path; }

    public String get(String key) throws InvalidRequestException {
        for (var pair : data) {
            if (pair.getKey().equals(key)) return pair.getValue().trim();
        }
        throw new InvalidRequestException("Missing field: " + key);
    }

    public int getInt(String key) throws InvalidRequestException {
        String value = get(key);
        try {
            Integer number = Integer.valueOf(value);
            return number;                                   // auto-unboxing
        } catch (NumberFormatException e) {
            throw new InvalidRequestException("'" + key + "' must be a whole number", e);
        }
    }

    public double getDouble(String key) throws InvalidRequestException {
        String value = get(key);
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new InvalidRequestException("'" + key + "' must be a number", e);
        }
    }
}
