package com.example.backend.stats;

import com.example.backend.account.AppUser;
import com.example.backend.trip.Fish;
import com.example.backend.trip.Species;
import com.example.backend.trip.Trip;
import com.example.backend.trip.TripRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest
{
    private static final String EMAIL = "angler@example.com";
    private static final AppUser OWNER = new AppUser(EMAIL, "not a real hash");

    @Mock
    private TripRepository repository;

    @InjectMocks
    private StatsService service;

    @Test
    void addsUpAllTrips()
    {
        StatsResponse stats = statsFor(
                trip("Belle Isle", fish(Species.PERCH, "Worm")),
                trip("River Rouge", fish(Species.WALLEYE, "Minnow"), fish(Species.PERCH, "Worm")),
                trip("Lake Erie"));

        assertEquals(3, stats.totalTrips());
        assertEquals(3, stats.totalFish());
        assertEquals("River Rouge", stats.bestLocation());
        assertEquals("Worm", stats.bestBait());
        assertEquals(List.of(new SpeciesCount(Species.PERCH, 2), new SpeciesCount(Species.WALLEYE, 1)),
                stats.fishBySpecies());
    }

    @Test
    void capitalLettersDoNotSplitANameInTwo()
    {
        StatsResponse stats = statsFor(
                trip("Belle Isle", fish(Species.PERCH, "Worm")),
                trip("Lake Erie", fish(Species.PERCH, "Minnow"), fish(Species.PERCH, "Minnow")),
                trip("belle isle", fish(Species.PERCH, "worm"), fish(Species.PERCH, "WORM")));

        assertEquals("Belle Isle", stats.bestLocation());
        assertEquals("Worm", stats.bestBait());
    }

    @Test
    void nothingIsBestWithoutFish()
    {
        StatsResponse stats = statsFor(trip("Belle Isle"));

        assertEquals(1, stats.totalTrips());
        assertEquals(0, stats.totalFish());
        assertNull(stats.bestLocation());
        assertNull(stats.bestBait());
        assertNull(stats.biggestFish());
        assertEquals(List.of(), stats.fishBySpecies());
    }

    @Test
    void biggestFishIsTheHeaviest()
    {
        StatsResponse stats = statsFor(
                trip("Belle Isle", new Fish(Species.PERCH, 0.8, 9, "Worm")),
                trip("Lake Erie", new Fish(Species.WALLEYE, 6.2, 25, "Minnow"), fish(Species.PERCH, "Worm")));

        assertEquals(Species.WALLEYE, stats.biggestFish().species());
        assertEquals(6.2, stats.biggestFish().weightLbs());
        assertEquals("Lake Erie", stats.biggestFish().location());
    }

    private StatsResponse statsFor(Trip... trips)
    {
        when(repository.findAllByOwnerEmailOrderByDateDescIdDesc(EMAIL)).thenReturn(List.of(trips));
        return service.getStats(EMAIL);
    }

    private static Trip trip(String location, Fish... fish)
    {
        return new Trip(OWNER, location, LocalDate.of(2026, 12, 1), List.of(fish), null, "");
    }

    private static Fish fish(Species species, String bait)
    {
        return new Fish(species, 1, 9, bait);
    }
}
