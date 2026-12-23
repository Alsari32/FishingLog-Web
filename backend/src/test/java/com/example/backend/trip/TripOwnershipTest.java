package com.example.backend.trip;

import com.example.backend.account.AppUser;
import com.example.backend.account.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Checks that nobody can see or change another user's trips
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TripOwnershipTest
{
    private static final String OWNER = "owner@example.com";
    private static final String STRANGER = "stranger@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TripRepository repository;

    @Autowired
    private AppUserRepository userRepository;

    private Long tripId;

    @BeforeEach
    void ownerHasOneTrip()
    {
        repository.deleteAll();
        userRepository.deleteAll();
        userRepository.save(new AppUser(STRANGER, "not a real hash"));
        AppUser owner = userRepository.save(new AppUser(OWNER, "not a real hash"));
        tripId = repository.save(new Trip(owner, "Secret spot", LocalDate.of(2026, 12, 1), List.of(), null, "")).getId();
    }

    @Test
    void strangerDoesNotSeeTheTrip() throws Exception
    {
        mockMvc.perform(get("/trips").with(user(STRANGER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/stats").with(user(STRANGER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTrips").value(0));
        mockMvc.perform(get("/trips/{id}", tripId).with(user(STRANGER)))
                .andExpect(status().isNotFound());
    }

    @Test
    void strangerCanNotEditOrDeleteTheTrip() throws Exception
    {
        mockMvc.perform(put("/trips/{id}", tripId).with(user(STRANGER)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"location\": \"Mine now\", \"date\": \"2026-12-01\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/trips/{id}", tripId).with(user(STRANGER)).with(csrf()))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/trips/{id}", tripId).with(user(OWNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("Secret spot"));
    }

    @Test
    void visitorWithoutALoginGets401() throws Exception
    {
        mockMvc.perform(get("/trips"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/trips/{id}", tripId))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/trips/{id}", tripId).with(csrf()))
                .andExpect(status().isUnauthorized());
    }
}
