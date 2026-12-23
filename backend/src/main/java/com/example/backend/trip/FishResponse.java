package com.example.backend.trip;

public record FishResponse(Species species, double weightLbs, double sizeInches, String bait)
{
    public static FishResponse from(Fish fish)
    {
        return new FishResponse(fish.getSpecies(), fish.getWeightLbs(), fish.getSizeInches(), fish.getBait());
    }
}
