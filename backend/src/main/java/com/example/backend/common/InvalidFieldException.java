package com.example.backend.common;

// For a wrong field that an annotation can't check, such as an email that is already taken
public class InvalidFieldException extends RuntimeException
{
    private final String field;

    public InvalidFieldException(String field, String message)
    {
        super(message);
        this.field = field;
    }

    public String getField() { return field; }
}
