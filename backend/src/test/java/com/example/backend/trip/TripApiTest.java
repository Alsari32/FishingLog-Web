package com.example.backend.trip;

import com.example.backend.account.AppUser;
import com.example.backend.account.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sends requests to the whole app as a logged-in user, with a real test database behind it
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser("angler@example.com")
class TripApiTest
{
    private static final String DETROIT_RIVER_TRIP = """
            {
              "location": "Detroit River",
              "date": "2026-12-20",
              "fish": [{"species": "PERCH", "weightLbs": 0.8, "sizeInches": 9, "bait": "Worm"}],
              "spot": {"latitude": 42.3, "longitude": -83.1}
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TripRepository repository;

    @Autowired
    private AppUserRepository userRepository;

    private AppUser owner;

    @BeforeEach
    void startWithOneUserAndNoTrips()
    {
        repository.deleteAll();
        userRepository.deleteAll();
        owner = userRepository.save(new AppUser("angler@example.com", "not a real hash"));
    }

    @Test
    void listIsEmptyWhenThereAreNoTrips() throws Exception
    {
        mockMvc.perform(get("/trips"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void addedTripIsSaved() throws Exception
    {
        mockMvc.perform(post("/trips").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(DETROIT_RIVER_TRIP))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber());

        mockMvc.perform(get("/trips"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].location").value("Detroit River"))
                .andExpect(jsonPath("$[0].date").value("2026-12-20"))
                .andExpect(jsonPath("$[0].fish.length()").value(1))
                .andExpect(jsonPath("$[0].fish[0].species").value("PERCH"))
                .andExpect(jsonPath("$[0].fish[0].weightLbs").value(0.8))
                .andExpect(jsonPath("$[0].fish[0].sizeInches").value(9.0))
                .andExpect(jsonPath("$[0].fish[0].bait").value("Worm"))
                .andExpect(jsonPath("$[0].spot.latitude").value(42.3))
                .andExpect(jsonPath("$[0].spot.longitude").value(-83.1));
    }

    @Test
    void newestTripComesFirst() throws Exception
    {
        repository.save(new Trip(owner, "Older", LocalDate.of(2026, 5, 1), List.of(), null, ""));
        repository.save(new Trip(owner, "Newest", LocalDate.of(2026, 7, 1), List.of(), null, ""));
        repository.save(new Trip(owner, "Oldest", LocalDate.of(2026, 3, 1), List.of(), null, ""));

        mockMvc.perform(get("/trips"))
                .andExpect(jsonPath("$[0].location").value("Newest"))
                .andExpect(jsonPath("$[1].location").value("Older"))
                .andExpect(jsonPath("$[2].location").value("Oldest"));
    }

    @Test
    void getsOneTripById() throws Exception
    {
        saveTrip("Belle Isle");
        Long id = saveTrip("Lake Erie");

        mockMvc.perform(get("/trips/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.location").value("Lake Erie"));
    }

    @Test
    void editingATripReplacesItsDetailsAndFish() throws Exception
    {
        Long id = saveTrip("Belle Isle");

        mockMvc.perform(put("/trips/{id}", id).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(DETROIT_RIVER_TRIP))
                .andExpect(status().isOk());

        mockMvc.perform(get("/trips/{id}", id))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.location").value("Detroit River"))
                .andExpect(jsonPath("$.date").value("2026-12-20"))
                .andExpect(jsonPath("$.fish.length()").value(1))
                .andExpect(jsonPath("$.fish[0].species").value("PERCH"))
                .andExpect(jsonPath("$.spot.latitude").value(42.3));
    }

    @Test
    void deletingATripLeavesTheOthers() throws Exception
    {
        Long deletedId = saveTrip("Belle Isle");
        Long keptId = saveTrip("Lake Erie");

        mockMvc.perform(delete("/trips/{id}", deletedId).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/trips"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(keptId))
                .andExpect(jsonPath("$[0].fish.length()").value(1));
    }

    @Test
    void missingTripReturns404() throws Exception
    {
        mockMvc.perform(get("/trips/0"))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/trips/0").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(DETROIT_RIVER_TRIP))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/trips/0").with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void badInputGetsAMessageForEachWrongField() throws Exception
    {
        String badTrip = """
                {
                  "location": " ",
                  "date": "%s",
                  "fish": [{"species": null, "weightLbs": 5000, "sizeInches": 5, "bait": ""}],
                  "spot": {"latitude": 91, "longitude": -181}
                }
                """.formatted(LocalDate.now().plusDays(2));

        mockMvc.perform(post("/trips").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(badTrip))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(8))
                .andExpect(jsonPath("$.errors['location']").value("Location can't be empty"))
                .andExpect(jsonPath("$.errors['date']").value("Date can't be in the future"))
                .andExpect(jsonPath("$.errors['fish[0].species']").value("Select a species"))
                .andExpect(jsonPath("$.errors['fish[0].weightLbs']").value("Weight has to be between 0.1 and 200 pounds"))
                .andExpect(jsonPath("$.errors['fish[0].sizeInches']").value("Size has to be between 6 and 80 inches"))
                .andExpect(jsonPath("$.errors['fish[0].bait']").value("Bait can't be empty"))
                .andExpect(jsonPath("$.errors['spot.latitude']").value("Latitude has to be between -90 and 90"))
                .andExpect(jsonPath("$.errors['spot.longitude']").value("Longitude has to be between -180 and 180"));

        mockMvc.perform(get("/trips"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void badEditLeavesTheTripUnchanged() throws Exception
    {
        Long id = saveTrip("Belle Isle");

        mockMvc.perform(put("/trips/{id}", id).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/trips/{id}", id))
                .andExpect(jsonPath("$.location").value("Belle Isle"));
    }

    @Test
    void unknownSpeciesIsRefused() throws Exception
    {
        String badTrip = DETROIT_RIVER_TRIP.replace("PERCH", "WALEYE");

        mockMvc.perform(post("/trips").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(badTrip))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Couldn't read the input. Check the choices, dates and numbers"));
    }

    // Puts a trip straight into the test database and returns its id
    private Long saveTrip(String location)
    {
        Fish walleye = new Fish(Species.WALLEYE, 4.5, 21, "Minnow");
        Trip trip = new Trip(owner, location, LocalDate.of(2026, 12, 1), List.of(walleye), null, "");
        return repository.save(trip).getId();
    }
}
