package com.example.backend.stats;

import java.util.List;

// bestLocation and bestBait are null until the first fish is caught
public record StatsResponse(
        int totalTrips,
        int totalFish,
        String bestLocation,
        String bestBait,
        List<SpeciesCount> fishBySpecies) {}
