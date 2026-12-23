package com.example.backend.trip;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long>
{
    // Newest trips first. Loads the fish in the same query, instead of one extra query per trip
    @EntityGraph(attributePaths = "fish")
    List<Trip> findAllByOrderByDateDescIdDesc();
}
