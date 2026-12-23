package com.example.backend.trip;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

@Embeddable
public record Spot(
        @DecimalMin(value = "-90", message = "Latitude has to be between -90 and 90")
        @DecimalMax(value = "90", message = "Latitude has to be between -90 and 90")
        double latitude,

        @DecimalMin(value = "-180", message = "Longitude has to be between -180 and 180")
        @DecimalMax(value = "180", message = "Longitude has to be between -180 and 180")
        double longitude) {}
