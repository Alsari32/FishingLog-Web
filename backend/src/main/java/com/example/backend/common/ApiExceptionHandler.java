package com.example.backend.common;

import com.example.backend.search.PlaceSearchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class ApiExceptionHandler
{
    // The input was read, but it broke one or more of the @Valid rules
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidInput(MethodArgumentNotValidException exception)
    {
        Map<String, String> errors = new TreeMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors())
        {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        return new ErrorResponse("Some fields need fixing", errors);
    }

    // The input passed the @Valid rules, but the code found a wrong field
    @ExceptionHandler(InvalidFieldException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidField(InvalidFieldException exception)
    {
        return new ErrorResponse("Some fields need fixing", Map.of(exception.getField(), exception.getMessage()));
    }

    @ExceptionHandler(PlaceSearchException.class)
    public ResponseEntity<ErrorResponse> handleFailedSearch(PlaceSearchException exception)
    {
        return ResponseEntity.status(exception.getStatus())
                .body(new ErrorResponse(exception.getMessage(), Map.of()));
    }

    // The input couldn't be read at all, such as an unknown species or a badly written date
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleUnreadableInput(HttpMessageNotReadableException exception)
    {
        return new ErrorResponse("Couldn't read the input. Check the choices, dates and numbers", Map.of());
    }
}
