package com.ticket.api;

import com.ticket.enums.StatusCode;

public class Response {
    private final StatusCode status;
    private final String body;

    public Response(StatusCode status, String body) {
        this.status = status;
        this.body = body;
    }

    public StatusCode getStatus() { return status; }
    public String getBody() { return body; }

    @Override
    public String toString() { return status + " : " + body; }
}
