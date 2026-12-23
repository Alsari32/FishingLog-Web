package com.example.backend.account;

import com.example.backend.common.InvalidFieldException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class AccountService
{
    // BCrypt, which scrambles the passwords, can't take more than this
    private static final int MAX_PASSWORD_BYTES = 72;

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final FindByIndexNameSessionRepository<?> sessions;

    public AccountService(AppUserRepository repository, PasswordEncoder passwordEncoder,
                          FindByIndexNameSessionRepository<?> sessions)
    {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.sessions = sessions;
    }

    public AccountResponse register(RegisterRequest request)
    {
        checkLength("password", request.password());

        AppUser user = new AppUser(request.email(), passwordEncoder.encode(request.password()));
        try
        {
            return AccountResponse.from(repository.saveAndFlush(user));
        }
        catch (DataIntegrityViolationException e)
        {
            // The database allows each email only once
            throw new InvalidFieldException("email", "This email already has an account");
        }
    }

    public AccountResponse getAccount(String email)
    {
        return AccountResponse.from(repository.findByEmail(email).orElseThrow());
    }

    // Logs the user out everywhere else, in case someone else knew the old password
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request, String currentSessionId)
    {
        checkLength("newPassword", request.newPassword());
        AppUser user = repository.findByEmail(email).orElseThrow();
        checkPassword(user, "currentPassword", request.currentPassword());

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        endSessions(email, currentSessionId);
    }

    // The database deletes the user's trips and fish along with the user
    @Transactional
    public void delete(String email, String password)
    {
        AppUser user = repository.findByEmail(email).orElseThrow();
        checkPassword(user, "password", password);

        repository.delete(user);
        endSessions(email, null);
    }

    private void checkPassword(AppUser user, String field, String password)
    {
        if (!passwordEncoder.matches(password, user.getPasswordHash()))
        {
            throw new InvalidFieldException(field, "Wrong password");
        }
    }

    private static void checkLength(String field, String password)
    {
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES)
        {
            throw new InvalidFieldException(field, "Password is too long");
        }
    }

    private void endSessions(String email, String sessionToKeep)
    {
        for (String id : sessions.findByPrincipalName(email).keySet())
        {
            if (!id.equals(sessionToKeep)) sessions.deleteById(id);
        }
    }
}
