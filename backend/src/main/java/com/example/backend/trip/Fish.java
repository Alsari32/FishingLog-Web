package com.example.backend.trip;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "fish")
public class Fish
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private Species species;

    private double weightLbs;
    private double sizeInches;
    private String bait;

    // JPA needs an empty constructor to build a fish from a database row
    protected Fish() {}

    public Fish(Species species, double weightLbs, double sizeInches, String bait)
    {
        this.species = species;
        this.weightLbs = weightLbs;
        this.sizeInches = sizeInches;
        this.bait = bait;
    }

    public Species getSpecies() { return species; }
    public double getWeightLbs() { return weightLbs; }
    public double getSizeInches() { return sizeInches; }
    public String getBait() { return bait; }
}
