package com.example.backend.trip;

import java.time.LocalDate;
import java.util.List;

public record TripResponse(Long id, String location, LocalDate date, List<FishResponse> fish, Spot spot,
                           String notes)
{
    public static TripResponse from(Trip trip)
    {
        List<FishResponse> fish = trip.getFish().stream().map(FishResponse::from).toList();
        return new TripResponse(trip.getId(), trip.getLocation(), trip.getDate(), fish, trip.getSpot(),
                trip.getNotes());
    }
}
