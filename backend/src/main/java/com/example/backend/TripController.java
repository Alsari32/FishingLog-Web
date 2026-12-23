package com.example.backend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController


public class TripController
{
    record Trip(Long id, String location, String date) {}

    private long nextId = 3;

    private final List<Trip> trips = new ArrayList<>(List.of(
            new Trip(1L, "Belle Isle", "2026-12-23"),
            new Trip(2L, "Lake Erie", "2026-12-01")
    ));

    @GetMapping("/trips")
    public List<Trip> trips()
    {
        return trips;
    }

    @PostMapping("/trips")
    public Trip addTrip(@RequestBody Trip trip)
    {
        Trip saved = new Trip(nextId++, trip.location(), trip.date());
        trips.add(saved);
        return saved;
    }
}
