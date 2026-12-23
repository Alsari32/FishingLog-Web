package com.example.backend.trip;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class TripService
{
    private final TripRepository repository;

    public TripService(TripRepository repository)
    {
        this.repository = repository;
    }

    public List<TripResponse> getTrips()
    {
        return repository.findAllByOrderByDateDescIdDesc().stream().map(TripResponse::from).toList();
    }

    public TripResponse getTrip(Long id)
    {
        return TripResponse.from(findTrip(id));
    }

    public TripResponse addTrip(TripRequest request)
    {
        Trip saved = repository.save(request.toTrip());
        return TripResponse.from(saved);
    }

    public TripResponse updateTrip(Long id, TripRequest request)
    {
        Trip trip = findTrip(id);
        Trip changes = request.toTrip();
        trip.update(changes.getLocation(), changes.getDate(), changes.getFish(), changes.getSpot());
        return TripResponse.from(trip);
    }

    public void deleteTrip(Long id)
    {
        repository.delete(findTrip(id));
    }

    private Trip findTrip(Long id)
    {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
