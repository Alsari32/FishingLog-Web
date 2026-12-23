package com.example.backend.trip;

import com.example.backend.account.AppUser;
import com.example.backend.account.AppUserRepository;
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
    private static final String EMAIL = "angler@example.com";
    private static final AppUser OWNER = new AppUser(EMAIL, "not a real hash");

    @Mock
    private TripRepository repository;

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private TripService service;

    @Test
    void extraSpacesAreRemovedFromLocationAndBait()
    {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(OWNER));
        when(repository.save(any(Trip.class))).thenAnswer(call -> call.getArgument(0));
        FishRequest perch = new FishRequest(Species.PERCH, 0.8, 9, " Worm ");

        TripResponse saved = service.addTrip(new TripRequest("  Belle Isle ", DATE, List.of(perch), null, null), EMAIL);

        assertEquals("Belle Isle", saved.location());
        assertEquals("Worm", saved.fish().getFirst().bait());
    }

    @Test
    void tripWithoutFishGetsAnEmptyList()
    {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(OWNER));
        when(repository.save(any(Trip.class))).thenAnswer(call -> call.getArgument(0));

        TripResponse saved = service.addTrip(new TripRequest("Belle Isle", DATE, null, null, null), EMAIL);

        assertEquals(List.of(), saved.fish());
    }

    @Test
    void editingReplacesTheOldFish()
    {
        Fish walleye = new Fish(Species.WALLEYE, 4.5, 21, "Minnow");
        Trip trip = new Trip(OWNER, "Belle Isle", DATE, List.of(walleye), null, "");
        when(repository.findByIdAndOwnerEmail(1L, EMAIL)).thenReturn(Optional.of(trip));
        FishRequest perch = new FishRequest(Species.PERCH, 0.8, 9, "Worm");

        TripResponse updated = service.updateTrip(1L, new TripRequest("Lake Erie", DATE, List.of(perch), null, null), EMAIL);

        assertEquals("Lake Erie", updated.location());
        assertEquals(List.of(new FishResponse(Species.PERCH, 0.8, 9, "Worm")), updated.fish());
    }

    @Test
    void deletingAMissingTripThrowsNotFound()
    {
        when(repository.findByIdAndOwnerEmail(99L, EMAIL)).thenReturn(Optional.empty());

        ResponseStatusException error =
                assertThrows(ResponseStatusException.class, () -> service.deleteTrip(99L, EMAIL));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(repository, never()).delete(any(Trip.class));
    }
}
