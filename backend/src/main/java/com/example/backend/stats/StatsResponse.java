package com.example.backend.stats;

import java.util.List;

// bestLocation, bestBait and biggestFish are null until the first fish is caught
public record StatsResponse(
        int totalTrips,
        int totalFish,
        String bestLocation,
        String bestBait,
        BiggestFish biggestFish,
        List<SpeciesCount> fishBySpecies) {}
