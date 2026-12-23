package com.example.backend.stats;

import com.example.backend.trip.Fish;
import com.example.backend.trip.Species;
import com.example.backend.trip.Trip;
import com.example.backend.trip.TripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class StatsService
{
    private final TripRepository repository;

    public StatsService(TripRepository repository)
    {
        this.repository = repository;
    }

    public StatsResponse getStats(String email)
    {
        List<Trip> trips = repository.findAllByOwnerEmailOrderByDateDescIdDesc(email);

        int totalFish = 0;
        NameCounter locations = new NameCounter();
        NameCounter baits = new NameCounter();
        Map<Species, Integer> species = new EnumMap<>(Species.class);
        BiggestFish biggest = null;

        for (Trip trip : trips)
        {
            totalFish += trip.getFish().size();
            locations.add(trip.getLocation(), trip.getFish().size());
            for (Fish fish : trip.getFish())
            {
                baits.add(fish.getBait(), 1);
                species.merge(fish.getSpecies(), 1, Integer::sum);
                if (biggest == null || fish.getWeightLbs() > biggest.weightLbs())
                {
                    biggest = BiggestFish.from(fish, trip);
                }
            }
        }

        List<SpeciesCount> fishBySpecies = species.entrySet().stream()
                .map(entry -> new SpeciesCount(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingInt(SpeciesCount::count).reversed())
                .toList();
        return new StatsResponse(trips.size(), totalFish, locations.best(), baits.best(), biggest, fishBySpecies);
    }

    // Adds up fish under a name. "Worm" and "worm" count as the same name,
    // and the user sees the spelling from their newest trip, because those come first
    private static class NameCounter
    {
        private final Map<String, Integer> counts = new LinkedHashMap<>();
        private final Map<String, String> spellings = new LinkedHashMap<>();

        void add(String name, int amount)
        {
            String key = name.toLowerCase();
            counts.merge(key, amount, Integer::sum);
            spellings.putIfAbsent(key, name);
        }

        // The name with the most fish, or null when there are no fish
        String best()
        {
            String best = null;
            int bestCount = 0;
            for (Map.Entry<String, Integer> entry : counts.entrySet())
            {
                if (entry.getValue() > bestCount)
                {
                    bestCount = entry.getValue();
                    best = spellings.get(entry.getKey());
                }
            }
            return best;
        }
    }
}
