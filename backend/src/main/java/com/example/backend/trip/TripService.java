package com.example.backend.trip;

import com.example.backend.account.AppUser;
import com.example.backend.account.AppUserRepository;
import com.example.backend.common.InvalidFieldException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class TripService
{
    // Keeps one account from filling up the database
    private static final int MAX_TRIPS = 2000;

    private final TripRepository repository;
    private final AppUserRepository userRepository;

    public TripService(TripRepository repository, AppUserRepository userRepository)
    {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public List<TripResponse> getTrips(String email)
    {
        return repository.findAllByOwnerEmailOrderByDateDescIdDesc(email).stream().map(TripResponse::from).toList();
    }

    public TripResponse getTrip(Long id, String email)
    {
        return TripResponse.from(findTrip(id, email));
    }

    public TripResponse addTrip(TripRequest request, String email)
    {
        if (repository.countByOwnerEmail(email) >= MAX_TRIPS)
        {
            throw new InvalidFieldException("location", "An account can have up to " + MAX_TRIPS + " trips");
        }
        AppUser owner = userRepository.findByEmail(email).orElseThrow();
        Trip saved = repository.save(request.toTrip(owner));
        return TripResponse.from(saved);
    }

    public TripResponse updateTrip(Long id, TripRequest request, String email)
    {
        Trip trip = findTrip(id, email);
        request.update(trip);
        return TripResponse.from(trip);
    }

    public void deleteTrip(Long id, String email)
    {
        repository.delete(findTrip(id, email));
    }

    // Someone else's trip gives the same 404 as a missing one, so nobody can find out it exists
    private Trip findTrip(Long id, String email)
    {
        return repository.findByIdAndOwnerEmail(id, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
