package com.example.backend.trip;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FishRequest(
        @NotNull(message = "Select a species")
        Species species,

        @DecimalMin(value = "0.1", message = "Weight has to be between 0.1 and 200 pounds")
        @DecimalMax(value = "200", message = "Weight has to be between 0.1 and 200 pounds")
        double weightLbs,

        @DecimalMin(value = "6", message = "Size has to be between 6 and 80 inches")
        @DecimalMax(value = "80", message = "Size has to be between 6 and 80 inches")
        double sizeInches,

        @NotBlank(message = "Bait can't be empty")
        @Size(max = 100, message = "Bait can have up to 100 characters")
        @Pattern(regexp = "\\P{Cntrl}*", message = "Bait has a character that can't be saved")
        String bait)
{
    public Fish toFish()
    {
        return new Fish(species, weightLbs, sizeInches, bait.strip());
    }
}
