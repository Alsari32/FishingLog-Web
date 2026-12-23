package com.example.backend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController


public class TripController
{
    record Trip(String location, String date) {}

    @GetMapping("/trips")
    public List<Trip> trips()
    {
        return List.of(
                new Trip("Belle Isle", "2026-12-23"),
                new Trip("Lake Erie","2026-12-1")
        );
    }
}
