package com.example.backend.stats;

import com.example.backend.trip.Fish;
import com.example.backend.trip.Species;
import com.example.backend.trip.Trip;

import java.time.LocalDate;

public record BiggestFish(Species species, double weightLbs, double sizeInches,
                          Long tripId, String location, LocalDate date)
{
    public static BiggestFish from(Fish fish, Trip trip)
    {
        return new BiggestFish(fish.getSpecies(), fish.getWeightLbs(), fish.getSizeInches(),
                trip.getId(), trip.getLocation(), trip.getDate());
    }
}
