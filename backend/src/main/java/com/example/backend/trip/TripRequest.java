package com.example.backend.trip;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;
import java.util.List;

public record TripRequest(
        @NotBlank(message = "Location can't be empty")
        String location,

        @NotNull(message = "Date is missing")
        @PastOrPresent(message = "Date can't be in the future")
        LocalDate date,

        List<@NotNull(message = "Fish is missing") @Valid FishRequest> fish,

        @Valid
        Spot spot)
{
    // A trip sent without any fish gets an empty list instead of null
    public TripRequest
    {
        if (fish == null)
        {
            fish = List.of();
        }
    }

    public Trip toTrip(Long id)
    {
        List<Fish> caught = fish.stream().map(FishRequest::toFish).toList();
        return new Trip(id, location.strip(), date, caught, spot);
    }
}
