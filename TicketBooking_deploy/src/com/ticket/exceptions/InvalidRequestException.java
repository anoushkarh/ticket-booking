package com.ticket.exceptions;

public class InvalidRequestException extends Exception {
    public InvalidRequestException(String message) { super(message); }

    /** Chained exception: keeps the original cause. */
    public InvalidRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
