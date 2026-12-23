package com.example.backend.account;

import com.example.backend.trip.TripRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccountApiTest
{
    private static final String EMAIL = "angler@example.com";
    private static final String PASSWORD = "walleye-123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private AppUserRepository repository;

    @BeforeEach
    void startWithNoAccounts()
    {
        tripRepository.deleteAll();
        repository.deleteAll();
    }

    @Test
    void newUserCanRegisterLogInAndLogOut() throws Exception
    {
        register(EMAIL, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.length()").value(2)); // only the id and email, never the password

        Cookie login = logIn(EMAIL, PASSWORD)
                .andExpect(status().isNoContent())
                .andReturn().getResponse().getCookie("SESSION");

        mockMvc.perform(get("/me").cookie(login))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL));

        mockMvc.perform(post("/logout").cookie(login).with(csrf()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/me").cookie(login))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void passwordIsSavedScrambled() throws Exception
    {
        register(EMAIL, PASSWORD);

        assertFalse(repository.findByEmail(EMAIL).orElseThrow().getPasswordHash().contains(PASSWORD));
    }

    @Test
    void capitalLettersInTheEmailDoNotMatter() throws Exception
    {
        register("Angler@Example.com", PASSWORD).andExpect(jsonPath("$.email").value(EMAIL));

        logIn("ANGLER@example.com", PASSWORD).andExpect(status().isNoContent());
    }

    @Test
    void wrongPasswordOrEmailGets401() throws Exception
    {
        register(EMAIL, PASSWORD);

        logIn(EMAIL, "wrong-password").andExpect(status().isUnauthorized());
        logIn("nobody@example.com", PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void sameEmailCanNotRegisterTwice() throws Exception
    {
        register(EMAIL, PASSWORD);

        register(EMAIL, "another-password")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("This email already has an account"));
    }

    @Test
    void badEmailAndPasswordGetMessages() throws Exception
    {
        register("not an email", "short")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("Enter a valid email"))
                .andExpect(jsonPath("$.errors.password").value("Password needs at least 8 characters"));

        register(EMAIL, "x".repeat(73))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value("Password is too long"));
    }

    @Test
    void changingThePasswordLogsOutOtherDevices() throws Exception
    {
        register(EMAIL, PASSWORD);
        Cookie laptop = loginCookie();
        Cookie phone = loginCookie();

        send("/me/password", laptop, "{\"currentPassword\": \"wrong\", \"newPassword\": \"new-password\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.currentPassword").value("Wrong password"));
        send("/me/password", laptop, "{\"currentPassword\": \"" + PASSWORD + "\", \"newPassword\": \"new-password\"}")
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/me").cookie(laptop)).andExpect(status().isOk());
        mockMvc.perform(get("/me").cookie(phone)).andExpect(status().isUnauthorized());
        logIn(EMAIL, PASSWORD).andExpect(status().isUnauthorized());
        logIn(EMAIL, "new-password").andExpect(status().isNoContent());
    }

    @Test
    void userCanDownloadAndDeleteEverything() throws Exception
    {
        register(EMAIL, PASSWORD);
        Cookie laptop = loginCookie();
        Cookie phone = loginCookie();
        send("/trips", laptop, """
                {"location": "Belle Isle", "date": "2026-12-01",
                 "fish": [{"species": "PERCH", "weightLbs": 1, "sizeInches": 9, "bait": "Worm"}]}""")
                .andExpect(status().isOk());

        mockMvc.perform(get("/me/export").cookie(laptop))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.trips[0].fish[0].bait").value("Worm"))
                .andExpect(jsonPath("$.length()").value(2));

        send("/me/delete", laptop, "{\"password\": \"wrong\"}")
                .andExpect(status().isBadRequest());
        send("/me/delete", laptop, "{\"password\": \"" + PASSWORD + "\"}")
                .andExpect(status().isNoContent());

        assertEquals(0, repository.count());
        assertEquals(0, tripRepository.count());
        mockMvc.perform(get("/me").cookie(laptop)).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/me").cookie(phone)).andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithoutTheCsrfTokenIsRefused() throws Exception
    {
        mockMvc.perform(post("/login").param("email", EMAIL).param("password", PASSWORD))
                .andExpect(status().isForbidden());
    }

    private ResultActions register(String email, String password) throws Exception
    {
        String account = "{\"email\": \"%s\", \"password\": \"%s\"}".formatted(email, password);
        return mockMvc.perform(post("/register").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(account));
    }

    private Cookie loginCookie() throws Exception
    {
        return logIn(EMAIL, PASSWORD).andReturn().getResponse().getCookie("SESSION");
    }

    private ResultActions send(String path, Cookie login, String json) throws Exception
    {
        return mockMvc.perform(post(path).cookie(login).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions logIn(String email, String password) throws Exception
    {
        return mockMvc.perform(post("/login").with(csrf()).param("email", email).param("password", password));
    }
}
