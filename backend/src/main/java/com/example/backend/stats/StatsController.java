package com.example.backend.stats;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class StatsController
{
    private final StatsService service;

    public StatsController(StatsService service)
    {
        this.service = service;
    }

    @GetMapping("/stats")
    public StatsResponse stats(Principal principal)
    {
        return service.getStats(principal.getName());
    }
}
