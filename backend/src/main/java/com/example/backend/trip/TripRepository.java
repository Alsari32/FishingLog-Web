package com.example.backend.trip;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long>
{
    // Spring writes these queries from the method names. The owner's email is always part of them,
    // so one user can never reach another user's trips
    Optional<Trip> findByIdAndOwnerEmail(Long id, String email);

    int countByOwnerEmail(String email);

    // Newest trips first. Loads the fish in the same query, instead of one extra query per trip
    @EntityGraph(attributePaths = "fish")
    List<Trip> findAllByOwnerEmailOrderByDateDescIdDesc(String email);
}
