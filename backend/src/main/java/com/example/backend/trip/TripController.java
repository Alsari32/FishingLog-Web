package com.example.backend.trip;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TripController
{
    private final TripService service;

    public TripController(TripService service)
    {
        this.service = service;
    }

    @GetMapping("/trips")
    public List<TripResponse> trips()
    {
        return service.getTrips();
    }

    @GetMapping("/trips/{id}")
    public TripResponse getTrip(@PathVariable Long id)
    {
        return service.getTrip(id);
    }

    @PostMapping("/trips")
    public TripResponse addTrip(@Valid @RequestBody TripRequest request)
    {
        return service.addTrip(request);
    }

    @PutMapping("/trips/{id}")
    public TripResponse updateTrip(@PathVariable Long id, @Valid @RequestBody TripRequest request)
    {
        return service.updateTrip(id, request);
    }

    @DeleteMapping("/trips/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTrip(@PathVariable Long id)
    {
        service.deleteTrip(id);
    }
}
