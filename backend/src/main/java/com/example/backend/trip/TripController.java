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
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController


public class TripController
{
    private long nextId = 3;

    private final List<Trip> trips = new ArrayList<>(List.of(
            new Trip(1L, "Belle Isle", LocalDate.of(2026, 12, 23),
                    List.of(new Fish(Species.WALLEYE, 4.5, 21, "Minnow")),
                    new Spot(42.34, -82.97)),
            new Trip(2L, "Lake Erie", LocalDate.of(2026, 12, 1), List.of(), null)
    ));

    @GetMapping("/trips")
    public List<Trip> trips()
    {
        return trips;
    }

    @GetMapping("/trips/{id}")
    public Trip getTrip(@PathVariable Long id)
    {
        for (Trip trip : trips)
        {
            if (trip.id().equals(id))
            {
                return trip;
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/trips")
    public Trip addTrip(@Valid @RequestBody TripRequest request)
    {
        Trip saved = request.toTrip(nextId++);
        trips.add(saved);
        return saved;
    }

    @PutMapping("/trips/{id}")
    public Trip updateTrip(@PathVariable Long id, @Valid @RequestBody TripRequest request)
    {
        for (int i = 0; i < trips.size(); i++)
        {
            if (trips.get(i).id().equals(id))
            {
                Trip updated = request.toTrip(id);
                trips.set(i, updated);
                return updated;
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/trips/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTrip(@PathVariable Long id)
    {
        boolean removed = trips.removeIf(trip -> trip.id().equals(id));
        if (!removed)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
