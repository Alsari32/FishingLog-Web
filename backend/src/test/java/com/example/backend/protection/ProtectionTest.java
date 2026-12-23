package com.example.backend.protection;

import com.example.backend.account.AppUser;
import com.example.backend.account.AppUserRepository;
import com.example.backend.trip.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Attacks the API the way a hacker would. The other tests run without limits and without a secret
@SpringBootTest(properties = {"rate-limit.enabled=true", "proxy-secret=test-secret"})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProtectionTest
{
    private static final String EMAIL = "angler@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private AppUserRepository userRepository;

    @BeforeEach
    void startWithOneUser()
    {
        tripRepository.deleteAll();
        userRepository.deleteAll();
        userRepository.save(new AppUser(EMAIL, "not a real hash"));
    }

    @Test
    void requestsThatSkipTheWebsiteAreRefused() throws Exception
    {
        mockMvc.perform(get("/me"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/me").header("X-Proxy-Secret", "wrong"))
                .andExpect(status().isForbidden());
        send(get("/me"), "203.0.113.1")
                .andExpect(status().isUnauthorized());
    }

    @Test
    void passwordGuessingFromOneAddressIsStopped() throws Exception
    {
        for (int i = 0; i < 20; i++)
        {
            logIn("someone" + i + "@example.com", "203.0.113.2").andExpect(status().isUnauthorized());
        }
        logIn("another@example.com", "203.0.113.2")
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "900"))
                .andExpect(jsonPath("$.message").value("Too many tries. Wait 15 minutes and try again"));
    }

    @Test
    void passwordGuessingFromManyAddressesIsStopped() throws Exception
    {
        for (int i = 0; i < 20; i++)
        {
            logIn("target@example.com", "198.51.100." + i).andExpect(status().isUnauthorized());
        }
        logIn("TARGET@example.com ", "198.51.100.200").andExpect(status().isTooManyRequests());
    }

    @Test
    void floodOfRequestsIsStopped() throws Exception
    {
        for (int i = 0; i < 300; i++)
        {
            send(get("/me"), "203.0.113.3").andExpect(status().isUnauthorized());
        }
        send(get("/me"), "203.0.113.3").andExpect(status().isTooManyRequests());
        send(get("/me"), "203.0.113.4").andExpect(status().isUnauthorized());
    }

    @Test
    void hugeRequestIsRefused() throws Exception
    {
        addTrip("x".repeat(BodySizeFilter.MAX_BYTES)).andExpect(status().isContentTooLarge());
    }

    @Test
    void databaseCommandsAreSavedAsPlainText() throws Exception
    {
        String attack = "'); DROP TABLE trips; --";
        addTrip(attack)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value(attack));

        send(get("/trips").with(user(EMAIL)), "203.0.113.5")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].location").value(attack));
        logIn("' OR '1'='1", "203.0.113.5").andExpect(status().isUnauthorized());
    }

    @Test
    void longTextAndHiddenCharactersAreRefused() throws Exception
    {
        addTrip("x".repeat(101))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.location").value("Location can have up to 100 characters"));
        addTrip("Belle\\u0000Isle")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.location").value("Location has a character that can't be saved"));
    }

    private ResultActions addTrip(String location) throws Exception
    {
        String trip = "{\"location\": \"%s\", \"date\": \"2026-12-01\"}".formatted(location);
        return send(post("/trips").with(user(EMAIL)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(trip), "203.0.113.6");
    }

    private ResultActions logIn(String email, String address) throws Exception
    {
        return send(post("/login").with(csrf()).param("email", email).param("password", "a-wrong-guess"), address);
    }

    // Sends a request the way it arrives from the website
    private ResultActions send(MockHttpServletRequestBuilder request, String address) throws Exception
    {
        return mockMvc.perform(request.header("X-Proxy-Secret", "test-secret").with(sent ->
        {
            sent.setRemoteAddr(address);
            return sent;
        }));
    }
}
