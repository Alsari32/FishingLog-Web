package com.example.backend.search;

import org.springframework.http.HttpStatus;

// For a place search that has no answer. The user sees the message
public class PlaceSearchException extends RuntimeException
{
    private final HttpStatus status;

    public PlaceSearchException(HttpStatus status, String message)
    {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}
