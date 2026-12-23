package com.example.backend.trip;

import com.example.backend.account.AppUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record TripRequest(
        @NotBlank(message = "Location can't be empty")
        @Size(max = 100, message = "Location can have up to 100 characters")
        @Pattern(regexp = "\\P{Cntrl}*", message = "Location has a character that can't be saved")
        String location,

        @NotNull(message = "Date is missing")
        @PastOrPresent(message = "Date can't be in the future")
        LocalDate date,

        @Size(max = MAX_FISH, message = "A trip can have up to " + MAX_FISH + " fish")
        List<@NotNull(message = "Fish is missing") @Valid FishRequest> fish,

        @Valid
        Spot spot)
{
    static final int MAX_FISH = 100;

    // A trip sent without any fish gets an empty list instead of null
    public TripRequest
    {
        if (fish == null)
        {
            fish = List.of();
        }
    }

    public Trip toTrip(AppUser owner)
    {
        return new Trip(owner, location.strip(), date, toFishList(), spot);
    }

    // Puts the new details on a saved trip
    public void update(Trip trip)
    {
        trip.update(location.strip(), date, toFishList(), spot);
    }

    private List<Fish> toFishList()
    {
        return fish.stream().map(FishRequest::toFish).toList();
    }
}
