package com.ticket.enums;

public enum StatusCode {
    OK(200, "OK"), CREATED(201, "Created"), BAD_REQUEST(400, "Bad Request"),
    NOT_FOUND(404, "Not Found"), CONFLICT(409, "Conflict");

    private final int code;
    private final String text;

    StatusCode(int code, String text) {
        this.code = code;
        this.text = text;
    }

    public int getCode() { return code; }

    @Override
    public String toString() { return code + " " + text; }
}
