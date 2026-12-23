package com.example.backend.trip;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Checks the trip rules on their own, with a pretend repository instead of a database
@ExtendWith(MockitoExtension.class)
class TripServiceTest
{
    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    @Mock
    private TripRepository repository;

    @InjectMocks
    private TripService service;

    @Test
    void extraSpacesAreRemovedFromLocationAndBait()
    {
        when(repository.save(any(Trip.class))).thenAnswer(call -> call.getArgument(0));
        FishRequest perch = new FishRequest(Species.PERCH, 0.8, 9, " Worm ");

        TripResponse saved = service.addTrip(new TripRequest("  Belle Isle ", DATE, List.of(perch), null));

        assertEquals("Belle Isle", saved.location());
        assertEquals("Worm", saved.fish().getFirst().bait());
    }

    @Test
    void tripWithoutFishGetsAnEmptyList()
    {
        when(repository.save(any(Trip.class))).thenAnswer(call -> call.getArgument(0));

        TripResponse saved = service.addTrip(new TripRequest("Belle Isle", DATE, null, null));

        assertEquals(List.of(), saved.fish());
    }

    @Test
    void editingReplacesTheOldFish()
    {
        Fish walleye = new Fish(Species.WALLEYE, 4.5, 21, "Minnow");
        when(repository.findById(1L)).thenReturn(Optional.of(new Trip("Belle Isle", DATE, List.of(walleye), null)));
        FishRequest perch = new FishRequest(Species.PERCH, 0.8, 9, "Worm");

        TripResponse updated = service.updateTrip(1L, new TripRequest("Lake Erie", DATE, List.of(perch), null));

        assertEquals("Lake Erie", updated.location());
        assertEquals(List.of(new FishResponse(Species.PERCH, 0.8, 9, "Worm")), updated.fish());
    }

    @Test
    void deletingAMissingTripThrowsNotFound()
    {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error =
                assertThrows(ResponseStatusException.class, () -> service.deleteTrip(99L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(repository, never()).delete(any(Trip.class));
    }
}
