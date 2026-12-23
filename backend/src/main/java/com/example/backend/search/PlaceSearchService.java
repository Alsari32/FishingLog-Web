package com.example.backend.search;

import com.example.backend.trip.Spot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

// Finds a place on the map with OpenStreetMap's free search, Nominatim. Its rules are at most
// one search per second for the whole app, saving the answers, and saying which app is asking
@Service
public class PlaceSearchService
{
    private static final Logger log = LoggerFactory.getLogger(PlaceSearchService.class);

    private static final Duration TIMEOUT = Duration.ofSeconds(10);
    private static final long ONE_SECOND = Duration.ofSeconds(1).toNanos();
    private static final int MAX_SAVED = 1000;

    private final String searchUrl;
    private final RestClient client;
    private long lastSearch = System.nanoTime() - ONE_SECOND;

    // An empty Optional remembers that nothing was found.
    // The oldest search is dropped when the map is full, so it can't use up the memory
    private final Map<String, Optional<Spot>> savedSearches = new LinkedHashMap<>()
    {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Optional<Spot>> eldest)
        {
            return size() > MAX_SAVED;
        }
    };

    // Nominatim sends an array of these, with more fields that we don't need
    private record Place(double lat, double lon) {}

    public PlaceSearchService(@Value("${place-search.url}") String searchUrl)
    {
        this.searchUrl = searchUrl;

        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(TIMEOUT).build());
        requests.setReadTimeout(TIMEOUT);
        this.client = RestClient.builder()
                .requestFactory(requests)
                .defaultHeader("User-Agent", "FishingLog-Web/1.0 (github.com/Alsari32/FishingLog-Web)")
                .build();
    }

    // synchronized lets one search in at a time, so two users can't both skip the wait
    public synchronized Spot search(String placeName)
    {
        String key = placeName.strip().toLowerCase();
        if (key.isEmpty())
        {
            throw new PlaceSearchException(HttpStatus.BAD_REQUEST, "Type a place to search for");
        }
        if (searchUrl.equalsIgnoreCase("off"))
        {
            throw new PlaceSearchException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Search is turned off right now. You can still click the map");
        }

        Optional<Spot> spot = savedSearches.get(key);
        if (spot == null)
        {
            spot = askNominatim(key);
            savedSearches.put(key, spot);
        }
        return spot.orElseThrow(() -> new PlaceSearchException(HttpStatus.NOT_FOUND,
                "Couldn't find that place. Try another name, or click the map"));
    }

    private Optional<Spot> askNominatim(String placeName)
    {
        try
        {
            waitForTurn();
            Place[] places = client.get()
                    .uri(searchUrl + "?q={place}&format=jsonv2&limit=1", placeName)
                    .retrieve()
                    .body(Place[].class);
            if (places == null || places.length == 0) return Optional.empty();
            return Optional.of(new Spot(places[0].lat(), places[0].lon()));
        }
        catch (RestClientException exception)
        {
            log.warn("Place search failed", exception);
            throw new PlaceSearchException(HttpStatus.BAD_GATEWAY,
                    "Search isn't working right now. You can still click the map");
        }
    }

    private void waitForTurn()
    {
        long wait = lastSearch + ONE_SECOND - System.nanoTime();
        try
        {
            if (wait > 0) Thread.sleep(Duration.ofNanos(wait));
        }
        catch (InterruptedException exception)
        {
            Thread.currentThread().interrupt();
            throw new PlaceSearchException(HttpStatus.SERVICE_UNAVAILABLE, "The search was stopped. Try again");
        }
        lastSearch = System.nanoTime();
    }
}
