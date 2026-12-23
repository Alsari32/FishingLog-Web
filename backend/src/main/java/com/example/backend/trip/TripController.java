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

import java.security.Principal;
import java.util.List;

// The principal is the logged-in user, and its name is their email
@RestController
public class TripController
{
    private final TripService service;

    public TripController(TripService service)
    {
        this.service = service;
    }

    @GetMapping("/trips")
    public List<TripResponse> trips(Principal principal)
    {
        return service.getTrips(principal.getName());
    }

    @GetMapping("/trips/{id}")
    public TripResponse getTrip(@PathVariable Long id, Principal principal)
    {
        return service.getTrip(id, principal.getName());
    }

    @PostMapping("/trips")
    public TripResponse addTrip(@Valid @RequestBody TripRequest request, Principal principal)
    {
        return service.addTrip(request, principal.getName());
    }

    @PutMapping("/trips/{id}")
    public TripResponse updateTrip(@PathVariable Long id, @Valid @RequestBody TripRequest request, Principal principal)
    {
        return service.updateTrip(id, request, principal.getName());
    }

    @DeleteMapping("/trips/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTrip(@PathVariable Long id, Principal principal)
    {
        service.deleteTrip(id, principal.getName());
    }
}
