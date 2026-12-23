package com.example.backend.account;

import com.example.backend.trip.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

        MockHttpSession session = (MockHttpSession) logIn(EMAIL, PASSWORD)
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession();

        mockMvc.perform(get("/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL));

        mockMvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(status().isNoContent());
        assertTrue(session.isInvalid());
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

    private ResultActions logIn(String email, String password) throws Exception
    {
        return mockMvc.perform(post("/login").with(csrf()).param("email", email).param("password", password));
    }
}
