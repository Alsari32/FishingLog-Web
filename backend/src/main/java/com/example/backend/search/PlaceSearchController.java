package com.example.backend.search;

import com.example.backend.trip.Spot;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PlaceSearchController
{
    private final PlaceSearchService service;

    public PlaceSearchController(PlaceSearchService service)
    {
        this.service = service;
    }

    // GET /places?query=Belle Isle
    @GetMapping("/places")
    public Spot search(@RequestParam String query)
    {
        return service.search(query);
    }
}
