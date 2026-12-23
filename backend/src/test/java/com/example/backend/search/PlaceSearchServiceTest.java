package com.example.backend.search;

import com.example.backend.trip.Spot;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Uses a small fake search server, so the tests never send anything to OpenStreetMap
class PlaceSearchServiceTest
{
    private static final String BELLE_ISLE = """
            [{"lat": "42.3432", "lon": "-82.9746", "display_name": "Belle Isle, Detroit"}]""";

    private HttpServer server;
    private String answer = BELLE_ISLE;
    private int status = 200;
    private final List<String> queries = new ArrayList<>();
    private final List<String> userAgents = new ArrayList<>();

    @BeforeEach
    void startFakeServer() throws IOException
    {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/search", exchange ->
        {
            queries.add(exchange.getRequestURI().getQuery());
            userAgents.add(exchange.getRequestHeaders().getFirst("User-Agent"));
            byte[] body = answer.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stopFakeServer()
    {
        server.stop(0);
    }

    private PlaceSearchService service()
    {
        return new PlaceSearchService("http://localhost:" + server.getAddress().getPort() + "/search");
    }

    @Test
    void findsAPlaceAndSaysWhichAppIsAsking()
    {
        assertEquals(new Spot(42.3432, -82.9746), service().search("Belle Isle"));

        assertEquals(List.of("q=belle isle&format=jsonv2&limit=1"), queries);
        assertTrue(userAgents.getFirst().contains("FishingLog-Web"));
    }

    @Test
    void sameSearchIsOnlySentOnce()
    {
        PlaceSearchService service = service();
        service.search("Belle Isle");
        service.search("  BELLE ISLE ");

        assertEquals(1, queries.size());
    }

    @Test
    void waitsASecondBetweenSearches()
    {
        PlaceSearchService service = service();
        service.search("Belle Isle");
        long start = System.nanoTime();
        service.search("Detroit River");

        long millis = Duration.ofNanos(System.nanoTime() - start).toMillis();
        assertTrue(millis >= 900, "Only waited " + millis + " ms");
    }

    @Test
    void placeThatDoesNotExistGives404()
    {
        answer = "[]";
        assertEquals(HttpStatus.NOT_FOUND, statusOf(service(), "asdfgh"));
    }

    @Test
    void brokenSearchGivesAMessageAndCanBeTriedAgain()
    {
        PlaceSearchService service = service();
        status = 500;
        assertEquals(HttpStatus.BAD_GATEWAY, statusOf(service, "Belle Isle"));

        status = 200;
        assertEquals(new Spot(42.3432, -82.9746), service.search("Belle Isle"));
    }

    @Test
    void searchCanBeTurnedOff()
    {
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, statusOf(new PlaceSearchService("off"), "Belle Isle"));
    }

    private static HttpStatus statusOf(PlaceSearchService service, String placeName)
    {
        return assertThrows(PlaceSearchException.class, () -> service.search(placeName)).getStatus();
    }
}
