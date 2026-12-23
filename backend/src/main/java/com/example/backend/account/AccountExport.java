package com.example.backend.account;

import com.example.backend.trip.TripResponse;

import java.util.List;

// Everything the site has saved about a user, except the scrambled password
public record AccountExport(String email, List<TripResponse> trips) {}
