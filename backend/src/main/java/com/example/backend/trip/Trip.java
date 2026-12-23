package com.example.backend.trip;

import java.util.List;

public record Trip(Long id, String location, String date, List<Fish> fish, Spot spot)
{
    // A trip sent without any fish gets an empty list instead of null
    public Trip
    {
        if (fish == null)
        {
            fish = List.of();
        }
    }
}
