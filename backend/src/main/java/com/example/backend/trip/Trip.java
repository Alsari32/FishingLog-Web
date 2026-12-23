package com.example.backend.trip;

import java.time.LocalDate;
import java.util.List;

public record Trip(Long id, String location, LocalDate date, List<Fish> fish, Spot spot) {}
